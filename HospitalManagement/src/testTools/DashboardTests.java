package TestTools;

import Appointments.Appointment;
import Appointments.AppointmentManager;
import DasboardService.ActivityLog;
import DasboardService.DataChangeListener;
import DasboardService.Events;
import DasboardService.HospitalEvents;
import Departments.Department;
import Doctors.Doctor;
import Pharmacy.PharmacyManager;
import Pharmacy.Prescription;
import Pharmacy.PrescriptionItem;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

/**
 * Tests for Dashboard services (HospitalEvents, Events, ActivityLog) and Dashboard metrics logic.
 */
public class DashboardTests {

    public static int[] runAll() {
        TestAssert.beginSuite("Dashboard");

        ArrayList<Appointment> savedApps = new ArrayList<>(AppointmentManager.getAppointments());
        ArrayList<Prescription> savedRx = new ArrayList<>(PharmacyManager.getPrescriptions());

        try {
            AppointmentManager.getAppointments().clear();
            PharmacyManager.getPrescriptions().clear();

            TestAssert.runTest("Events.hasLevel matches only configured levels", () -> {
                Events ev = new Events("Test", Events.LEVEL_ACTIVITY, Events.LEVEL_COUNTERS);
                TestAssert.assertEquals("Test", ev.getMessage(), "Event message");
                TestAssert.assertTrue(ev.hasLevel(Events.LEVEL_ACTIVITY), "Has ACTIVITY");
                TestAssert.assertTrue(ev.hasLevel(Events.LEVEL_COUNTERS), "Has COUNTERS");
                TestAssert.assertFalse(ev.hasLevel(Events.LEVEL_SCHEDULE), "Does not have SCHEDULE");
            });

            TestAssert.runTest("HospitalEvents delivers events, supports unsubscribe, isolates failing listeners", () -> {
                List<String> received = new ArrayList<>();
                DataChangeListener broken = ev -> {
                    throw new RuntimeException("Simulated broken screen");
                };
                DataChangeListener healthy = ev -> received.add(ev.getMessage());

                HospitalEvents.subscribe(broken);
                HospitalEvents.subscribe(healthy);
                try {
                    HospitalEvents.publish(new Events("ping-1", Events.LEVEL_ACTIVITY));
                    TestAssert.assertEquals(1, received.size(), "Healthy listener still notified");
                    TestAssert.assertEquals("ping-1", received.get(0), "Correct payload");

                    HospitalEvents.unsubscribe(healthy);
                    HospitalEvents.publish(new Events("ping-2", Events.LEVEL_ACTIVITY));
                    TestAssert.assertEquals(1, received.size(), "Unsubscribed listener not notified");
                } finally {
                    HospitalEvents.unsubscribe(broken);
                    HospitalEvents.unsubscribe(healthy);
                }
            });

            TestAssert.runTest("ActivityLog filters LEVEL_ACTIVITY, orders newest-first, and caps at n", () -> {
                ActivityLog log = new ActivityLog();
                log.start();
                log.start(); // idempotent check

                try {
                    HospitalEvents.publish(new Events("ignored-event", Events.LEVEL_COUNTERS));
                    HospitalEvents.publish(new Events("event-1", Events.LEVEL_ACTIVITY));
                    HospitalEvents.publish(new Events("event-2", Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE));
                    HospitalEvents.publish(new Events("event-3", Events.LEVEL_ACTIVITY));

                    ArrayList<String> latest2 = log.getrecent(2);
                    TestAssert.assertEquals(2, latest2.size(), "Capped at 2");
                    TestAssert.assertTrue(latest2.get(0).endsWith(": event-3"), "Newest first (event-3)");
                    TestAssert.assertTrue(latest2.get(1).endsWith(": event-2"), "Second newest (event-2)");

                    ArrayList<String> all = log.getrecent(10);
                    TestAssert.assertEquals(3, all.size(), "No duplicates from double start(), ignored non-activity");
                } finally {
                    HospitalEvents.unsubscribe(log);
                }
            });

            TestAssert.runTest("Dashboard counters, schedule sorting, and today-only revenue match spec", () -> {
                Doctor doc = new Doctor("DASH-DR", "General Medicine");
                Department dept = new Department("DEP-6", "General Medicine");
                LocalDate today = LocalDate.now();
                LocalDate tomorrow = today.plusDays(1);

                Appointment late = new Appointment("P-D1", doc, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 15, 30);
                Appointment early = new Appointment("P-D1", doc, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 9, 0);
                Appointment cancelled = new Appointment("P-D2", doc, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 11, 0);
                Appointment completed = new Appointment("P-D3", doc, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 8, 30);
                Appointment tomApp = new Appointment("P-D4", doc, dept, tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear(), 10, 0);

                early.checkInAppointment(); // P-D1 arrived
                late.checkInAppointment();  // P-D1 same patient again -> counted once in Patients Today!
                cancelled.cancelAppointment();
                completed.checkInAppointment();
                completed.startAppointment();
                completed.completeAppointment();

                AppointmentManager.addAppointment(late);
                AppointmentManager.addAppointment(early);
                AppointmentManager.addAppointment(cancelled);
                AppointmentManager.addAppointment(completed);
                AppointmentManager.addAppointment(tomApp);

                ArrayList<Appointment> todays = AppointmentManager.getByDay(
                        today.getDayOfMonth(), today.getMonthValue(), today.getYear());
                todays.sort(Comparator.comparingInt(Appointment::getHour).thenComparingInt(Appointment::getMinute));

                TestAssert.assertEquals(4, todays.size(), "Tomorrow excluded from today's schedule");
                TestAssert.assertEquals(8, todays.get(0).getHour(), "Earliest appointment first (08:30)");
                TestAssert.assertEquals(15, todays.get(3).getHour(), "Latest appointment last (15:30)");

                int bookedCount = 0;
                HashSet<String> arrivedPatients = new HashSet<>();
                for (Appointment a : todays) {
                    String s = a.getAppointmentStatus().name();
                    if (!s.equals("CANCELLED")) {
                        bookedCount++;
                    }
                    if (s.equals("CHECKED_IN") || s.equals("IN_PROGRESS") || s.equals("COMPLETED")) {
                        arrivedPatients.add(a.getPatientID());
                    }
                }
                TestAssert.assertEquals(3, bookedCount, "Cancelled excluded from Appointments counter");
                TestAssert.assertEquals(2, arrivedPatients.size(), "Unique arrived patients (P-D1, P-D3)");

                ArrayList<PrescriptionItem> todayItems = new ArrayList<>();
                todayItems.add(new PrescriptionItem("M-1", "Med A", "500mg", "2/day", "5d", "", 3, 2, 25.0)); // 50.00
                ArrayList<PrescriptionItem> yestItems = new ArrayList<>();
                yestItems.add(new PrescriptionItem("M-2", "Med B", "250mg", "1/day", "3d", "", 4, 4, 100.0)); // 400.00 (yesterday)

                PharmacyManager.getPrescriptions().add(new Prescription("TEST-D-1", "P-D1", "DASH-DR", today, "PARTIAL", "", todayItems));
                PharmacyManager.getPrescriptions().add(new Prescription("TEST-D-2", "P-D2", "DASH-DR", today.minusDays(1), "DISPENSED", "", yestItems));

                double revenueToday = 0;
                for (Prescription rx : PharmacyManager.getPrescriptions()) {
                    if (rx.getDate().equals(today)) {
                        revenueToday += PharmacyManager.getDispensedCost(rx);
                    }
                }
                TestAssert.assertEquals(50.0, revenueToday, 0.001, "Only today's dispensed revenue counted");
            });

        } finally {
            AppointmentManager.getAppointments().clear();
            AppointmentManager.getAppointments().addAll(savedApps);
            PharmacyManager.getPrescriptions().clear();
            PharmacyManager.getPrescriptions().addAll(savedRx);
        }

        return TestAssert.endSuite();
    }

    public static void main(String[] args) {
        int[] result = runAll();
        if (result[1] > 0) {
            System.exit(1);
        }
    }
}
