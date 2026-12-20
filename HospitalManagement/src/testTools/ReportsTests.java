package TestTools;

import Appointments.Appointment;
import Appointments.AppointmentManager;
import Departments.Department;
import Doctors.Doctor;
import Pharmacy.PharmacyManager;
import Pharmacy.Prescription;
import Pharmacy.PrescriptionItem;
import TimeManager.AllTimeManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Tests for daily reporting logic (matching ReportsPanel) and calendar leap-year checks.
 */
public class ReportsTests {

    public static int[] runAll() {
        TestAssert.beginSuite("Reports");

        ArrayList<Appointment> savedApps = new ArrayList<>(AppointmentManager.getAppointments());
        ArrayList<Prescription> savedRx = new ArrayList<>(PharmacyManager.getPrescriptions());

        try {
            AppointmentManager.getAppointments().clear();
            PharmacyManager.getPrescriptions().clear();

            TestAssert.runTest("AllTimeManager.isLeapYear handles century rules accurately", () -> {
                TestAssert.assertTrue(AllTimeManager.isLeapYear(2024), "2024 is leap year");
                TestAssert.assertFalse(AllTimeManager.isLeapYear(2026), "2026 is not leap year");
                TestAssert.assertFalse(AllTimeManager.isLeapYear(1900), "1900 is not leap year");
                TestAssert.assertTrue(AllTimeManager.isLeapYear(2000), "2000 is leap year");
            });

            TestAssert.runTest("Daily appointment report filters by date, sorts by time, counts statuses", () -> {
                Doctor doc = new Doctor("REP-DR", "Neurology");
                Department dept = new Department("DEP-4", "Neurology");
                LocalDate target = LocalDate.of(2026, 6, 15);
                LocalDate other = target.plusDays(1);

                Appointment aBooked = new Appointment("P-R1", doc, dept, target.getDayOfMonth(), target.getMonthValue(), target.getYear(), 14, 0);
                Appointment aCompleted = new Appointment("P-R2", doc, dept, target.getDayOfMonth(), target.getMonthValue(), target.getYear(), 9, 15);
                Appointment aCancelled = new Appointment("P-R3", doc, dept, target.getDayOfMonth(), target.getMonthValue(), target.getYear(), 11, 30);
                Appointment aOtherDay = new Appointment("P-R4", doc, dept, other.getDayOfMonth(), other.getMonthValue(), other.getYear(), 8, 0);

                aCompleted.checkInAppointment();
                aCompleted.startAppointment();
                aCompleted.completeAppointment();
                aCancelled.cancelAppointment();

                AppointmentManager.addAppointment(aBooked);
                AppointmentManager.addAppointment(aCompleted);
                AppointmentManager.addAppointment(aCancelled);
                AppointmentManager.addAppointment(aOtherDay);

                ArrayList<Appointment> dayList = AppointmentManager.getByDay(
                        target.getDayOfMonth(), target.getMonthValue(), target.getYear());
                dayList.sort(Comparator.comparingInt(Appointment::getHour).thenComparingInt(Appointment::getMinute));

                TestAssert.assertEquals(3, dayList.size(), "Only target date appointments included");
                TestAssert.assertEquals(9, dayList.get(0).getHour(), "First row is 09:15");
                TestAssert.assertEquals(11, dayList.get(1).getHour(), "Second row is 11:30");
                TestAssert.assertEquals(14, dayList.get(2).getHour(), "Third row is 14:00");

                int completed = 0, booked = 0, cancelled = 0;
                for (Appointment a : dayList) {
                    switch (a.getAppointmentStatus().name()) {
                        case "COMPLETED":
                            completed++;
                            break;
                        case "BOOKED":
                            booked++;
                            break;
                        case "CANCELLED":
                            cancelled++;
                            break;
                        default:
                            break;
                    }
                }
                TestAssert.assertEquals(1, completed, "Completed count");
                TestAssert.assertEquals(1, booked, "Booked count");
                TestAssert.assertEquals(1, cancelled, "Cancelled count");
            });

            TestAssert.runTest("Daily pharmacy report sums dispensed items and revenue, skips pending/rejected/other days", () -> {
                LocalDate target = LocalDate.of(2026, 6, 15);

                ArrayList<PrescriptionItem> fullItems = new ArrayList<>();
                fullItems.add(new PrescriptionItem("M-1", "Drug 1", "10mg", "1/day", "5d", "", 2, 2, 30.0)); // 60.0
                fullItems.add(new PrescriptionItem("M-2", "Drug 2", "20mg", "2/day", "5d", "", 3, 1, 15.5)); // 15.5

                ArrayList<PrescriptionItem> pendingItems = new ArrayList<>();
                pendingItems.add(new PrescriptionItem("M-3", "Drug 3", "5mg", "1/day", "5d", "", 5, 0, 100.0)); // excluded

                ArrayList<PrescriptionItem> otherDayItems = new ArrayList<>();
                otherDayItems.add(new PrescriptionItem("M-4", "Drug 4", "5mg", "1/day", "5d", "", 2, 2, 50.0)); // excluded

                PharmacyManager.getPrescriptions().add(new Prescription("TEST-R-1", "P-R1", "REP-DR", target, "PARTIAL", "", fullItems));
                PharmacyManager.getPrescriptions().add(new Prescription("TEST-R-2", "P-R2", "REP-DR", target, "PENDING", "", pendingItems));
                PharmacyManager.getPrescriptions().add(new Prescription("TEST-R-3", "P-R3", "REP-DR", target.minusDays(1), "DISPENSED", "", otherDayItems));

                int includedRows = 0;
                int itemsSold = 0;
                double revenue = 0;
                for (Prescription rx : PharmacyManager.getPrescriptions()) {
                    if (!rx.getDate().equals(target)) {
                        continue;
                    }
                    int qty = 0;
                    for (PrescriptionItem item : rx.getItems()) {
                        qty += item.getDispensedQty();
                    }
                    if (qty == 0) {
                        continue;
                    }
                    includedRows++;
                    itemsSold += qty;
                    revenue += PharmacyManager.getDispensedCost(rx);
                }

                TestAssert.assertEquals(1, includedRows, "Only dispensed target-date prescription counted");
                TestAssert.assertEquals(3, itemsSold, "Total dispensed items (2 + 1)");
                TestAssert.assertEquals(75.5, revenue, 0.001, "Total dispensed revenue (60.0 + 15.5)");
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
