package TestTools;

import Appointments.Appointment;
import Appointments.AppointmentFileManager;
import Appointments.AppointmentManager;
import Contacts.EmergencyContactBuilder;
import Departments.Department;
import Departments.DepartmentManager;
import Doctors.Doctor;
import Doctors.DoctorManager;
import Patient.Patient;
import Patient.PatientBuilder;
import Patient.PatientManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for Appointment, AppointmentState transitions, AppointmentManager, and AppointmentFileManager.
 */
public class AppointmentsTests {

    private static Patient addPatient(String id, String first, String last, List<String> createdIds) {
        Patient p = new PatientBuilder()
                .setPatientId(id)
                .setPatientFirstName(first)
                .setPatientLastName(last)
                .setPatientPhone("01011112222")
                .setPatientAddress("Test Street")
                .setPatientDay(1)
                .setPatientMonth(1)
                .setPatientYear(1992)
                .setPatientEmergencyContact(new EmergencyContactBuilder()
                        .setContactName("EC")
                        .setContactNumber("01033334444")
                        .build())
                .buildoldPatient();
        PatientManager.getPatients().add(p);
        createdIds.add(id);
        return p;
    }

    public static int[] runAll() {
        TestAssert.beginSuite("Appointments");

        ArrayList<Patient> savedPatients = new ArrayList<>(PatientManager.getPatients());
        ArrayList<Appointment> savedApps = new ArrayList<>(AppointmentManager.getAppointments());
        int savedPatientCount = Patient.getPatientCount();
        byte[] csvBackup = TestAssert.backupPatientsCsv();
        List<String> createdIds = new ArrayList<>();

        try {
            PatientManager.getPatients().clear();
            AppointmentManager.getAppointments().clear();

            Patient p1 = addPatient("P-A1", "Hassan", "Reda", createdIds);
            Patient p2 = addPatient("P-A2", "Maha", "Zaki", createdIds);
            Doctor doc1 = DoctorManager.searchById("DR-1");
            Doctor doc2 = DoctorManager.searchById("DR-2");
            Department dept1 = DepartmentManager.searchById("DEP-1");
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            LocalDate nextWeek = LocalDate.now().plusDays(3);

            TestAssert.runTest("book valid future appointment succeeds", () -> {
                Appointment a = AppointmentManager.book(p1.getPatientId(), doc1, dept1,
                        tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear(), 10, 0);
                TestAssert.assertNotNull(a, "Booked appointment should not be null");
                TestAssert.assertEquals("BOOKED", a.getAppointmentStatus().name(), "Initial status is BOOKED");
                TestAssert.assertEquals(1, AppointmentManager.getNumAppointments(), "Total appointments count");
                TestAssert.assertEquals(1, p1.getPatientAppointments().size(), "Added to patient's list");
                TestAssert.assertNotNull(AppointmentManager.searchByID(a.getAppointmentID()), "Searchable by ID");
            });

            TestAssert.runTest("book validation rejects missing patient, null doctor, bad date/time, past, double-book", () -> {
                TestAssert.assertNull(AppointmentManager.book("NO-SUCH-PATIENT", doc1, dept1,
                        tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear(), 11, 0),
                        "Missing patient rejected");
                TestAssert.assertEquals("Patient not found", AppointmentManager.getLastError(), "Error message");

                TestAssert.assertNull(AppointmentManager.book(p1.getPatientId(), null, dept1,
                        tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear(), 11, 0),
                        "Null doctor rejected");
                TestAssert.assertEquals("Doctor not found", AppointmentManager.getLastError(), "Error message");

                TestAssert.assertNull(AppointmentManager.book(p1.getPatientId(), doc1, dept1,
                        30, 2, tomorrow.getYear(), 11, 0),
                        "Feb 30 rejected");
                TestAssert.assertEquals("Invalid date or time", AppointmentManager.getLastError(), "Error message");

                TestAssert.assertNull(AppointmentManager.book(p1.getPatientId(), doc1, dept1,
                        tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear(), 25, 0),
                        "Hour 25 rejected");

                LocalDate yesterday = LocalDate.now().minusDays(1);
                TestAssert.assertNull(AppointmentManager.book(p1.getPatientId(), doc1, dept1,
                        yesterday.getDayOfMonth(), yesterday.getMonthValue(), yesterday.getYear(), 10, 0),
                        "Past date rejected");
                TestAssert.assertEquals("Cannot book in the past", AppointmentManager.getLastError(), "Error message");

                TestAssert.assertNull(AppointmentManager.book(p2.getPatientId(), doc1, dept1,
                        tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear(), 10, 0),
                        "Double booking same doctor & slot rejected");
                TestAssert.assertEquals("Slot already booked", AppointmentManager.getLastError(), "Error message");

                // Different doctor at same time is allowed
                Appointment otherDoc = AppointmentManager.book(p2.getPatientId(), doc2, dept1,
                        tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear(), 10, 0);
                TestAssert.assertNotNull(otherDoc, "Different doctor same time allowed");
            });

            TestAssert.runTest("state machine enforces BOOKED -> CHECKED_IN -> IN_PROGRESS -> COMPLETED", () -> {
                Appointment a = AppointmentManager.book(p1.getPatientId(), doc1, dept1,
                        nextWeek.getDayOfMonth(), nextWeek.getMonthValue(), nextWeek.getYear(), 9, 30);
                TestAssert.assertNotNull(a, "Booked appointment");

                TestAssert.assertFalse(AppointmentManager.start(a.getAppointmentID()), "Cannot start before check-in");
                TestAssert.assertFalse(AppointmentManager.complete(a.getAppointmentID()), "Cannot complete before start");

                TestAssert.assertTrue(AppointmentManager.checkIn(a.getAppointmentID()), "Check-in succeeds");
                TestAssert.assertEquals("CHECKED_IN", a.getAppointmentStatus().name(), "Status CHECKED_IN");

                TestAssert.assertFalse(AppointmentManager.checkIn(a.getAppointmentID()), "Cannot check-in twice");
                TestAssert.assertTrue(AppointmentManager.start(a.getAppointmentID()), "Start succeeds");
                TestAssert.assertEquals("IN_PROGRESS", a.getAppointmentStatus().name(), "Status IN_PROGRESS");

                TestAssert.assertFalse(AppointmentManager.cancel(a.getAppointmentID()), "Cannot cancel IN_PROGRESS");
                TestAssert.assertTrue(AppointmentManager.complete(a.getAppointmentID()), "Complete succeeds");
                TestAssert.assertEquals("COMPLETED", a.getAppointmentStatus().name(), "Status COMPLETED");

                TestAssert.assertFalse(AppointmentManager.cancel(a.getAppointmentID()), "Cannot cancel COMPLETED");
                TestAssert.assertFalse(a.canReschedule(), "Cannot reschedule COMPLETED");
            });

            TestAssert.runTest("cancel and no-show free the doctor's slot for rebooking", () -> {
                LocalDate d = LocalDate.now().plusDays(4);
                Appointment a1 = AppointmentManager.book(p1.getPatientId(), doc1, dept1,
                        d.getDayOfMonth(), d.getMonthValue(), d.getYear(), 14, 0);
                TestAssert.assertTrue(AppointmentManager.cancel(a1.getAppointmentID()), "Cancel succeeds");
                TestAssert.assertEquals("CANCELLED", a1.getAppointmentStatus().name(), "Status CANCELLED");

                Appointment a2 = AppointmentManager.book(p2.getPatientId(), doc1, dept1,
                        d.getDayOfMonth(), d.getMonthValue(), d.getYear(), 14, 0);
                TestAssert.assertNotNull(a2, "Rebooking cancelled slot succeeds");

                TestAssert.assertTrue(AppointmentManager.markNoShow(a2.getAppointmentID()), "Mark NO_SHOW succeeds");
                TestAssert.assertEquals("NO_SHOW", a2.getAppointmentStatus().name(), "Status NO_SHOW");

                Appointment a3 = AppointmentManager.book(p1.getPatientId(), doc1, dept1,
                        d.getDayOfMonth(), d.getMonthValue(), d.getYear(), 14, 0);
                TestAssert.assertNotNull(a3, "Rebooking no-show slot succeeds");
            });

            TestAssert.runTest("reschedule moves valid appointment and rejects conflicts/completed", () -> {
                LocalDate d = LocalDate.now().plusDays(5);
                Appointment a = AppointmentManager.book(p1.getPatientId(), doc1, dept1,
                        d.getDayOfMonth(), d.getMonthValue(), d.getYear(), 15, 0);
                Appointment blocker = AppointmentManager.book(p2.getPatientId(), doc1, dept1,
                        d.getDayOfMonth(), d.getMonthValue(), d.getYear(), 16, 0);
                TestAssert.assertNotNull(blocker, "Blocker appointment created");

                TestAssert.assertFalse(AppointmentManager.reschedule(a.getAppointmentID(),
                        d.getDayOfMonth(), d.getMonthValue(), d.getYear(), 16, 0),
                        "Cannot reschedule into taken slot");
                TestAssert.assertTrue(AppointmentManager.reschedule(a.getAppointmentID(),
                        d.getDayOfMonth(), d.getMonthValue(), d.getYear(), 15, 30),
                        "Reschedule to free slot succeeds");
                TestAssert.assertEquals(15, a.getHour(), "Updated hour");
                TestAssert.assertEquals(30, a.getMinute(), "Updated minute");
                TestAssert.assertFalse(AppointmentManager.isSlotAvailable(doc1.getDoctorId(),
                        d.atTime(15, 30), null), "New slot marked unavailable");
                TestAssert.assertTrue(AppointmentManager.isSlotAvailable(doc1.getDoctorId(),
                        d.atTime(15, 0), null), "Old slot freed");
            });

            TestAssert.runTest("query helpers filter by patient, day, week, doctor, and status", () -> {
                int byP1 = AppointmentManager.getByPatient(p1.getPatientId()).size();
                TestAssert.assertTrue(byP1 >= 4, "getByPatient returns p1's appointments");

                ArrayList<Appointment> tomorrowApps = AppointmentManager.getByDay(
                        tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear());
                TestAssert.assertEquals(2, tomorrowApps.size(), "Two appointments booked for tomorrow");

                ArrayList<Appointment> doc1Tomorrow = AppointmentManager.getByDoctorAndDay(
                        doc1.getDoctorId(), tomorrow.getDayOfMonth(), tomorrow.getMonthValue(), tomorrow.getYear());
                TestAssert.assertEquals(1, doc1Tomorrow.size(), "One DR-1 appointment tomorrow");

                ArrayList<Appointment> weekApps = AppointmentManager.getByWeek(LocalDate.now());
                TestAssert.assertEquals(AppointmentManager.getNumAppointments(), weekApps.size(),
                        "All test appointments fall inside next 7 days");

                TestAssert.assertEquals(1, AppointmentManager.countByStatus("COMPLETED"), "1 COMPLETED");
                TestAssert.assertEquals(1, AppointmentManager.countByStatus("CANCELLED"), "1 CANCELLED");
                TestAssert.assertEquals(1, AppointmentManager.countByStatus("NO_SHOW"), "1 NO_SHOW");
            });

            TestAssert.runTest("AppointmentFileManager saveAll and loadAll round-trip", () -> {
                int before = AppointmentManager.getNumAppointments();
                AppointmentFileManager.saveAll();
                AppointmentFileManager.loadAll();
                TestAssert.assertEquals(before, AppointmentManager.getNumAppointments(), "Loaded count matches saved");
            });

        } finally {
            PatientManager.setPatients(savedPatients);
            AppointmentManager.getAppointments().clear();
            AppointmentManager.getAppointments().addAll(savedApps);
            Patient.setPatientCount(savedPatientCount);
            TestAssert.restorePatientsCsv(csvBackup);
            TestAssert.deletePatientDirs(createdIds);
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
