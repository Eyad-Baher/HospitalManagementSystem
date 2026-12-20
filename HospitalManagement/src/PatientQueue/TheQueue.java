package PatientQueue;

import DasboardService.Events;
import DasboardService.HospitalEvents;
import java.util.ArrayList;
import java.util.PriorityQueue;

public class TheQueue {

    private PriorityQueue<PatientSlot> patientQueue = new PriorityQueue<>(PatientSlot.ORDER);
    private ArrayList<PatientSlot> calledList = new ArrayList<>();

    public boolean addToQueue(PatientSlot ps) {
        if (ps == null || !ps.isArrived()) {
            return false;
        }
        patientQueue.add(ps);
        return true;
    }

    public PatientSlot callNext() {
        PatientSlot ps = patientQueue.poll();
        if (ps == null) {
            return null;
        }
        while (ps != null && !ps.getAppointment().getAppointmentStatus().name().equals("CHECKED_IN")) {
            ps = patientQueue.poll();
        }
        if (ps == null) {          
            return null;
        }
        ps.callPatient();
        calledList.add(ps);
        return ps;
    }

    public boolean consultPatient(PatientSlot ps) {
        if (!calledList.contains(ps)) {        // only a called patient can be seen
            return false;
        }
        ps.consultPatient();
        return ps.isInConsultation();
    }

    public boolean markDone(PatientSlot ps) {
        if (!calledList.contains(ps)) {
            return false;
        }
        ps.donePatient();
        if (ps.isDone()) {
            calledList.remove(ps);
            return true;
        }
        return false;
    }

    public boolean markUnanswered(PatientSlot ps) {
        if (!calledList.contains(ps)) {
            return false;
        }
        ps.markUnanswered();
        if (ps.isNotAnswered()) {
            calledList.remove(ps);
            return true;
        }
        return false;
    }

    public ArrayList<PatientSlot> getWaiting() {
        ArrayList<PatientSlot> list = new ArrayList<>(patientQueue);   // copy
        list.sort(PatientSlot.ORDER);
        return list;
    }

    public ArrayList<PatientSlot> getCalled() {
        return new ArrayList<>(calledList);
    }

    public int waitingCount() {
        return patientQueue.size();
    }
}
