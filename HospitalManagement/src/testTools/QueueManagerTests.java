package TestTools;

import Appointments.Appointment;
import Appointments.AppointmentManager;
import Contacts.EmergencyContactBuilder;
import Departments.Department;
import Doctors.Doctor;
import Patient.Patient;
import Patient.PatientBuilder;
import Patient.PatientManager;
import PatientQueue.PatientSlot;
import PatientQueue.QueueManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for PatientSlot, TheQueue, and QueueManager.
 */
public class QueueManagerTests {

    private static int docSeq = 1;

    private static Doctor uniqueDoctor() {
        return new Doctor("QTEST-DR-" + (docSeq++), "Cardiology");
    }

    private static Patient addPatient(String id, String first, String last, List<String> createdIds) {
        Patient p = new PatientBuilder()
                .setPatientId(id)
                .setPatientFirstName(first)
                .setPatientLastName(last)
                .setPatientPhone("01099990000")
                .setPatientAddress("Queue Lane")
                .setPatientDay(2)
                .setPatientMonth(2)
                .setPatientYear(1990)
                .setPatientEmergencyContact(new EmergencyContactBuilder()
                        .setContactName("EC")
                        .setContactNumber("01088887777")
                        .build())
                .buildoldPatient();
        PatientManager.getPatients().add(p);
        createdIds.add(id);
        return p;
    }

    private static void drainDoctor(String doctorId) {
        while (QueueManager.callNext(doctorId) != null) {
            // drain waiting queue for test doctor
        }
    }

    public static int[] runAll() {
        TestAssert.beginSuite("QueueManager");

        ArrayList<Patient> savedPatients = new ArrayList<>(PatientManager.getPatients());
        ArrayList<Appointment> savedApps = new ArrayList<>(AppointmentManager.getAppointments());
        int savedPatientCount = Patient.getPatientCount();
        byte[] csvBackup = TestAssert.backupPatientsCsv();
        List<String> createdIds = new ArrayList<>();
        List<String> usedDoctors = new ArrayList<>();

        try {
            PatientManager.getPatients().clear();
            AppointmentManager.getAppointments().clear();

            Patient p1 = addPatient("P-Q1", "Adam", "Fathy", createdIds);
            Patient p2 = addPatient("P-Q2", "Dina", "Gamal", createdIds);
            Patient p3 = addPatient("P-Q3", "Rami", "Nabil", createdIds);
            Patient p4 = addPatient("P-Q4", "Salma", "Wael", createdIds);
            Department dept = new Department("DEP-1", "Cardiology");
            LocalDate today = LocalDate.now();

            TestAssert.runTest("checkIn rejects null args and mismatched patient", () -> {
                Doctor dr = uniqueDoctor();
                usedDoctors.add(dr.getDoctorId());
                Appointment a = new Appointment(p1.getPatientId(), dr, dept,
                        today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 10, 0);

                TestAssert.assertNull(QueueManager.checkIn(null, a, 10, 0, 3), "Null patient rejected");
                TestAssert.assertNull(QueueManager.checkIn(p1, null, 10, 0, 3), "Null appointment rejected");
                TestAssert.assertNull(QueueManager.checkIn(p2, a, 10, 0, 3), "Wrong patient rejected");
                TestAssert.assertEquals("BOOKED", a.getAppointmentStatus().name(), "Appointment unchanged");
            });

            TestAssert.runTest("checkIn rejects non-BOOKED appointment", () -> {
                Doctor dr = uniqueDoctor();
                usedDoctors.add(dr.getDoctorId());
                Appointment a = new Appointment(p1.getPatientId(), dr, dept,
                        today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 10, 0);
                a.cancelAppointment();

                TestAssert.assertNull(QueueManager.checkIn(p1, a, 10, 0, 2), "Cancelled appointment cannot check in");
            });

            TestAssert.runTest("priority ordering: Emergency (1) < Urgent (2) < Normal (3) with FIFO ties", () -> {
                Doctor dr = uniqueDoctor();
                usedDoctors.add(dr.getDoctorId());

                Appointment a1 = new Appointment(p1.getPatientId(), dr, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 9, 0);
                Appointment a2 = new Appointment(p2.getPatientId(), dr, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 9, 30);
                Appointment a3 = new Appointment(p3.getPatientId(), dr, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 10, 0);
                Appointment a4 = new Appointment(p4.getPatientId(), dr, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 10, 30);

                PatientSlot normal1 = QueueManager.checkIn(p1, a1, 9, 0, 3);
                PatientSlot urgent = QueueManager.checkIn(p2, a2, 9, 5, 2);
                PatientSlot emergency = QueueManager.checkIn(p3, a3, 9, 10, 1);
                PatientSlot normal2 = QueueManager.checkIn(p4, a4, 9, 15, 3);

                TestAssert.assertEquals("CHECKED_IN", a1.getAppointmentStatus().name(), "Check-in transitions status");
                TestAssert.assertEquals(4, QueueManager.getWaiting(dr.getDoctorId()).size(), "4 waiting for doctor");

                TestAssert.assertEquals(emergency.getPatientSlotToken(), QueueManager.callNext(dr.getDoctorId()).getPatientSlotToken(), "Emergency called 1st");
                TestAssert.assertEquals(urgent.getPatientSlotToken(), QueueManager.callNext(dr.getDoctorId()).getPatientSlotToken(), "Urgent called 2nd");
                TestAssert.assertEquals(normal1.getPatientSlotToken(), QueueManager.callNext(dr.getDoctorId()).getPatientSlotToken(), "First Normal called 3rd");
                TestAssert.assertEquals(normal2.getPatientSlotToken(), QueueManager.callNext(dr.getDoctorId()).getPatientSlotToken(), "Second Normal called 4th");
                TestAssert.assertNull(QueueManager.callNext(dr.getDoctorId()), "Empty queue returns null");
            });

            TestAssert.runTest("full consultation lifecycle: call -> start -> finish updates counts and status", () -> {
                Doctor dr = uniqueDoctor();
                usedDoctors.add(dr.getDoctorId());
                Appointment a = new Appointment(p1.getPatientId(), dr, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 11, 0);

                PatientSlot ps = QueueManager.checkIn(p1, a, 10, 50, 2);
                TestAssert.assertEquals("Waiting", ps.getStatus(), "Initial slot status is Waiting");
                TestAssert.assertFalse(QueueManager.startConsultation(ps), "Cannot start before calling");
                TestAssert.assertFalse(QueueManager.finish(ps), "Cannot finish before calling");
                TestAssert.assertFalse(QueueManager.markNoResponse(ps), "Cannot mark no-response before calling");

                int calledBefore = QueueManager.countCalled();
                int inConsultBefore = QueueManager.countInConsultation();

                PatientSlot called = QueueManager.callNext(dr.getDoctorId());
                TestAssert.assertNotNull(called, "Patient called");
                TestAssert.assertEquals("Called", called.getStatus(), "Slot status Called");
                TestAssert.assertEquals(calledBefore + 1, QueueManager.countCalled(), "Called count +1");

                TestAssert.assertTrue(QueueManager.startConsultation(called), "Start consultation succeeds");
                TestAssert.assertEquals("In Consultation", called.getStatus(), "Slot status In Consultation");
                TestAssert.assertEquals("IN_PROGRESS", a.getAppointmentStatus().name(), "Appointment IN_PROGRESS");
                TestAssert.assertEquals(inConsultBefore + 1, QueueManager.countInConsultation(), "In consultation count +1");

                TestAssert.assertTrue(QueueManager.finish(called), "Finish succeeds");
                TestAssert.assertEquals("Done", called.getStatus(), "Slot status Done");
                TestAssert.assertEquals("COMPLETED", a.getAppointmentStatus().name(), "Appointment COMPLETED");
                TestAssert.assertEquals(inConsultBefore, QueueManager.countInConsultation(), "In consultation count restored");
            });

            TestAssert.runTest("markNoResponse sets NO_SHOW and removes from called list", () -> {
                Doctor dr = uniqueDoctor();
                usedDoctors.add(dr.getDoctorId());
                Appointment a = new Appointment(p2.getPatientId(), dr, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 12, 0);

                QueueManager.checkIn(p2, a, 11, 55, 3);
                PatientSlot called = QueueManager.callNext(dr.getDoctorId());
                TestAssert.assertTrue(QueueManager.markNoResponse(called), "No-response succeeds");
                TestAssert.assertEquals("No Response", called.getStatus(), "Slot status No Response");
                TestAssert.assertEquals("NO_SHOW", a.getAppointmentStatus().name(), "Appointment NO_SHOW");
                TestAssert.assertFalse(QueueManager.getAllCalled().contains(called), "Removed from called list");
            });

            TestAssert.runTest("callNext skips appointment cancelled after check-in and isolates doctors", () -> {
                Doctor drA = uniqueDoctor();
                Doctor drB = uniqueDoctor();
                usedDoctors.add(drA.getDoctorId());
                usedDoctors.add(drB.getDoctorId());

                Appointment cancelledAfter = new Appointment(p1.getPatientId(), drA, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 13, 0);
                Appointment validA = new Appointment(p2.getPatientId(), drA, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 13, 30);
                Appointment validB = new Appointment(p3.getPatientId(), drB, dept, today.getDayOfMonth(), today.getMonthValue(), today.getYear(), 13, 0);

                QueueManager.checkIn(p1, cancelledAfter, 12, 50, 1); // Emergency, then cancelled
                PatientSlot slotA = QueueManager.checkIn(p2, validA, 12, 55, 3);
                PatientSlot slotB = QueueManager.checkIn(p3, validB, 12, 56, 3);
                cancelledAfter.cancelAppointment();

                PatientSlot calledA = QueueManager.callNext(drA.getDoctorId());
                TestAssert.assertEquals(slotA.getPatientSlotToken(), calledA.getPatientSlotToken(), "Cancelled slot skipped");
                TestAssert.assertEquals(1, QueueManager.getWaiting(drB.getDoctorId()).size(), "Doctor B queue unaffected");
                TestAssert.assertEquals(slotB.getPatientSlotToken(), QueueManager.callNext(drB.getDoctorId()).getPatientSlotToken(), "Doctor B calls own patient");
            });

        } finally {
            for (String drId : usedDoctors) {
                drainDoctor(drId);
            }
            // Clear any remaining called slots created during the test suite
            for (PatientSlot ps : QueueManager.getAllCalled()) {
                if (ps.getAppointment().getAppointmentDoctor().getDoctorId().startsWith("QTEST-DR-")) {
                    if (ps.isInConsultation()) {
                        QueueManager.finish(ps);
                    } else {
                        QueueManager.markNoResponse(ps);
                    }
                }
            }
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
