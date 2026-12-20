package PatientQueue;

import Appointments.Appointment;
import Appointments.AppointmentManager;
import DasboardService.Events;
import DasboardService.HospitalEvents;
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
            HospitalEvents.publish(new Events(ps.getPatientSlotToken() + " checked in",
                    Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
            return ps;
        } else {
            return null;
        }

    }

    public static PatientSlot callNext(String doctorId) {
        PatientSlot ps = getQueue(doctorId).callNext();
        if (ps != null) {                                   
            HospitalEvents.publish(new Events(ps.getPatientSlotToken() + " was called",
                    Events.LEVEL_ACTIVITY, Events.LEVEL_COUNTERS));
        }
        return ps;
    }

    public static boolean startConsultation(PatientSlot ps) {
        if (ps == null) {
            return false;
        }
        boolean ok = getQueueOf(ps).consultPatient(ps);

        if (ok) {
            HospitalEvents.publish(new Events(ps.getPatientSlotToken() + " started the consultation",
                    Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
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
            HospitalEvents.publish(new Events(ps.getPatientSlotToken() + " finished the consultation",
                    Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
            AppointmentManager.saveFor(ps.getAppointment().getPatientID());
            String billingError = Billing.BillingManager.chargeConsultation(ps.getAppointment());
            if (billingError != null) {
                System.err.println("Billing: " + billingError);
            }
        }

        return ok;
    }

    public static boolean markNoResponse(PatientSlot ps) {
        if (ps == null) {
            return false;
        }
        boolean ok = getQueueOf(ps).markUnanswered(ps);

        if (ok) {
            HospitalEvents.publish(new Events(ps.getPatientSlotToken() + " did not respond (no-show)",
                    Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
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
