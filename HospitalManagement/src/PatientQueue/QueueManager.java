package PatientQueue;

import Appointments.Appointment;
import Appointments.AppointmentManager;
import Patient.Patient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class QueueManager {

    private static Map<String, TheQueue> queues = new HashMap<>();

    private static String doctorIdOf(PatientSlot ps) {
        return ps.getAppointment().getAppointmentDoctor().getDoctorId();
    }

    private static TheQueue getQueue(String doctorId) {
        return queues.computeIfAbsent(doctorId, id -> new TheQueue());
    }

    private static TheQueue getQueueOf(PatientSlot ps) {
        return getQueue(doctorIdOf(ps));
    }

    public static PatientSlot checkIn(Patient p, Appointment a, int hour, int min, int priority) {
        if (p == null || a == null) {
            return null;
        }
        if (!a.getPatientID().equals(p.getPatientId())) {
            return null;
        }

        PatientSlot ps = new PatientSlot(p, a, hour, min, priority);
        ps.arrivePatient();
        if (!ps.isArrived()) {
            return null;
        }

        if (getQueueOf(ps).addToQueue(ps)) {
            AppointmentManager.saveFor(a.getPatientID());
            return ps;
        } else {
            return null;
        }

    }

    public static PatientSlot callNext(String doctorId) {
        return getQueue(doctorId).callNext();
    }

    public static boolean startConsultation(PatientSlot ps) {
        if (ps == null) {
            return false;
        }
        boolean ok = getQueueOf(ps).consultPatient(ps);
        
        if(ok)
        {
            AppointmentManager.saveFor(ps.getAppointment().getPatientID());
        }
        return ok;
    }

    public static boolean finish(PatientSlot ps) {
        if (ps == null) {
            return false;
        }
        boolean ok;
        if (ok = getQueueOf(ps).markDone(ps)) {
            AppointmentManager.saveFor(ps.getAppointment().getPatientID());
        }

        return ok;
    }

    public static boolean markNoResponse(PatientSlot ps) {
        if (ps == null) {
            return false;
        }
        boolean ok = getQueueOf(ps).markUnanswered(ps);
        
        if(ok)
        {
            AppointmentManager.saveFor(ps.getAppointment().getPatientID());
        }
        return ok;
    }

    public static ArrayList<PatientSlot> getWaiting(String doctorId) {
        TheQueue q = queues.get(doctorId);
        if (q == null) {
            return new ArrayList<>();
        }
        return q.getWaiting();
    }

    public static ArrayList<PatientSlot> getAllWaiting() {
        ArrayList<PatientSlot> all = new ArrayList<>();
        for (TheQueue q : queues.values()) {
            all.addAll(q.getWaiting());
        }
        all.sort(PatientSlot.ORDER);
        return all;
    }

    public static ArrayList<PatientSlot> getAllCalled() {
        ArrayList<PatientSlot> all = new ArrayList<>();
        for (TheQueue q : queues.values()) {
            all.addAll(q.getCalled());
        }
        return all;
    }

    public static int countWaiting() {
        int total = 0;
        for (TheQueue q : queues.values()) {
            total += q.waitingCount();
        }
        return total;
    }

    // called but not yet in consultation
    public static int countCalled() {
        int total = 0;
        for (PatientSlot ps : getAllCalled()) {
            if (!ps.isInConsultation()) {
                total++;
            }
        }
        return total;
    }

    public static int countInConsultation() {
        int total = 0;
        for (PatientSlot ps : getAllCalled()) {
            if (ps.isInConsultation()) {
                total++;
            }
        }
        return total;
    }
}
