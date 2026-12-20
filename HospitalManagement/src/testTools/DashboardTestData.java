package TestTools;

import Appointments.Appointment;
import Appointments.AppointmentManager;
import DasboardService.Events;
import DasboardService.HospitalEvents;
import Departments.Department;
import Doctors.Doctor;
import Patient.Patient;
import Patient.PatientManager;
import PatientQueue.QueueManager;
import Pharmacy.PharmacyManager;
import Pharmacy.Prescription;
import Pharmacy.PrescriptionItem;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;

/**
 * TEST ONLY. Creates fake data in memory (nothing is saved to the csv files)
 * and publishes the same events the real managers publish, so the dashboard
 * reacts exactly like it would for real use.
 *
 * Doctor and Department are still stubs, so we use anonymous subclasses that
 * only know their id. When your teammate finishes the real classes, replace
 * the two fake objects below with real ones.
 */
public class DashboardTestData {

    public static final String FAKE_DOCTOR_ID = "TEST-D1";

    private static final Doctor DOCTOR = new Doctor() {
        @Override
        public String getDoctorId() {
            return FAKE_DOCTOR_ID;
        }
    };
    private static final Department DEPT = new Department() {
        @Override
        public String getDepartmentId() {
            return "TEST-DEP1";
        }
    };

    private static final ArrayList<Appointment> normalAppointments = new ArrayList<>(); // can be advanced / cancelled
    private static final ArrayList<Appointment> queueAppointments = new ArrayList<>();  // belong to the waiting queue
    private static final ArrayList<Prescription> sales = new ArrayList<>();
    private static final Random rnd = new Random();
    private static int eventCount = 0;
    private static int saleCount = 0;
    private static int patientCursor = 0;

    public static boolean hasPatients() {
        return !PatientManager.getPatients().isEmpty();
    }

    private static Patient nextPatient() {
        ArrayList<Patient> all = PatientManager.getPatients();
        if (all.isEmpty()) {
            return null;
        }
        return all.get(patientCursor++ % all.size());
    }

    private static Appointment newAppointment(Patient p, LocalDate date) {
        int hour = 8 + rnd.nextInt(10);               // 08:00 - 17:30, random so we can see the sorting
        int minute = rnd.nextBoolean() ? 0 : 30;
        return new Appointment(p.getPatientId(), DOCTOR, DEPT,
                date.getDayOfMonth(), date.getMonthValue(), date.getYear(), hour, minute);
    }

    private static boolean isToday(Appointment a) {
        LocalDate t = LocalDate.now();
        return a.getDay() == t.getDayOfMonth() && a.getMonth() == t.getMonthValue() && a.getYear() == t.getYear();
    }

    // ---------- actions the buttons call ----------

    public static void fireEvent() {
        eventCount++;
        HospitalEvents.publish(new Events("Test event #" + eventCount, Events.LEVEL_ACTIVITY));
    }

    public static Appointment book(LocalDate date) {
        Patient p = nextPatient();
        if (p == null) {
            return null;
        }
        Appointment a = newAppointment(p, date);
        AppointmentManager.addAppointment(a);
        normalAppointments.add(a);
        HospitalEvents.publish(new Events(p.getPatientId() + " booked appointment " + a.getAppointmentID(),
                Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
        return a;
    }

    /** BOOKED -> CHECKED_IN -> IN_PROGRESS -> COMPLETED. Returns false if it can't move. */
    private static boolean step(Appointment a) {
        String s = a.getAppointmentStatus().name();
        String text;
        if (s.equals("BOOKED") && a.checkInAppointment()) {
            text = " has checked in";
        } else if (s.equals("CHECKED_IN") && a.startAppointment()) {
            text = " appointment is in progress";
        } else if (s.equals("IN_PROGRESS") && a.completeAppointment()) {
            text = " has completed the appointment";
        } else {
            return false;
        }
        HospitalEvents.publish(new Events(a.getPatientID() + text,
                Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
        return true;
    }

    public static boolean advanceOne() {
        for (Appointment a : normalAppointments) {
            if (step(a)) {
                return true;
            }
        }
        return false;
    }

    private static boolean cancel(Appointment a) {
        if (!a.cancelAppointment()) {
            return false;
        }
        HospitalEvents.publish(new Events(a.getPatientID() + " cancelled appointment " + a.getAppointmentID(),
                Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
        return true;
    }

    public static boolean cancelOne() {
        for (Appointment a : normalAppointments) {
            if (a.getAppointmentStatus().name().equals("BOOKED") && cancel(a)) {
                return true;
            }
        }
        return false;
    }

    /** Books an appointment for today and checks the patient into the doctor's queue. */
    public static boolean addToQueue() {
        Patient p = nextPatient();
        if (p == null) {
            return false;
        }
        Appointment a = newAppointment(p, LocalDate.now());
        AppointmentManager.addAppointment(a);
        queueAppointments.add(a);
        // QueueManager publishes its own "checked in" event
        // (note: it also saves this patient's appointments file, which is empty here)
        return QueueManager.checkIn(p, a, a.getHour(), a.getMinute(), 1 + rnd.nextInt(2)) != null;
    }

    public static boolean callNext() {
        return QueueManager.callNext(FAKE_DOCTOR_ID) != null;
    }

    public static void sale(LocalDate date) {
        Patient p = nextPatient();
        int qty = 1 + rnd.nextInt(4);
        double price = 10 + rnd.nextInt(40);                      // whole prices so the total is easy to check
        ArrayList<PrescriptionItem> items = new ArrayList<>();
        items.add(new PrescriptionItem("MED-TEST", "Test Medicine", "500mg", "2/day", "5 days",
                "after food", qty, qty, price));                   // fully dispensed
        String patientId = (p == null) ? "P-0" : p.getPatientId();
        // the id must NOT start with "RX-", the Prescription class would try to read a number from it
        Prescription rx = new Prescription("TESTRX-" + (++saleCount), patientId, FAKE_DOCTOR_ID,
                date, "DISPENSED", "", items);
        PharmacyManager.getPrescriptions().add(rx);
        sales.add(rx);
        HospitalEvents.publish(new Events("Dispensed " + qty + " x Test Medicine ("
                + rx.getPrescriptionId() + ")", Events.LEVEL_ACTIVITY, Events.LEVEL_COUNTERS));
    }

    public static void resetAll() {
        try {
            while (QueueManager.callNext(FAKE_DOCTOR_ID) != null) {
                // drain the waiting queue (queue entries can't be deleted any other way)
            }
        } catch (RuntimeException ex) {
            // ignore, restart the program to clear the queue completely
        }
        AppointmentManager.getAppointments().removeAll(normalAppointments);
        AppointmentManager.getAppointments().removeAll(queueAppointments);
        PharmacyManager.getPrescriptions().removeAll(sales);
        normalAppointments.clear();
        queueAppointments.clear();
        sales.clear();
        HospitalEvents.publish(new Events("Test data cleared",
                Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
    }

    /**
     * One click demo. Expected result (with at least 8 different patients loaded):
     * Appointments 7, Patients Today 5, Waiting Queue 2, 8 rows in the schedule.
     */
    public static void loadSample() {
        resetAll();
        Appointment[] a = new Appointment[6];
        for (int i = 0; i < 6; i++) {
            a[i] = book(LocalDate.now());
        }
        step(a[0]); step(a[0]); step(a[0]);     // COMPLETED
        step(a[1]); step(a[1]);                 // IN_PROGRESS
        step(a[2]);                             // CHECKED_IN
        cancel(a[3]);                           // CANCELLED
                                                // a[4], a[5] stay BOOKED
        book(LocalDate.now().plusDays(1));      // tomorrow: must NOT appear
        addToQueue();
        addToQueue();
        sale(LocalDate.now());
        sale(LocalDate.now());
        sale(LocalDate.now().minusDays(1));     // yesterday: must NOT count
        fireEvent();
    }

    /** Works out what the dashboard SHOULD show, using its own lists (not the dashboard's code). */
    public static String expectedSummary() {
        ArrayList<Appointment> all = new ArrayList<>(normalAppointments);
        all.addAll(queueAppointments);

        int rows = 0;
        int booked = 0;
        HashSet<String> arrived = new HashSet<>();
        for (Appointment a : all) {
            if (!isToday(a)) {
                continue;
            }
            rows++;
            String s = a.getAppointmentStatus().name();
            if (!s.equals("CANCELLED")) {
                booked++;
            }
            if (s.equals("CHECKED_IN") || s.equals("IN_PROGRESS") || s.equals("COMPLETED")) {
                arrived.add(a.getPatientID());
            }
        }

        double revenue = 0;
        for (Prescription rx : sales) {
            if (rx.getDate().equals(LocalDate.now())) {
                revenue += PharmacyManager.getDispensedCost(rx);
            }
        }

        return "Appointments: " + booked
                + "   |   Patients Today: " + arrived.size()
                + "   |   Waiting Queue: " + QueueManager.countWaiting()
                + "   |   Revenue: " + String.format("%.2f", revenue)
                + "   |   Schedule rows: " + rows;
    }
}