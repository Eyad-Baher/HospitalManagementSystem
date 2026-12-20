package TestTools;

import Contacts.EmergencyContact;
import Contacts.EmergencyContactBuilder;
import DasboardService.DataChangeListener;
import DasboardService.Events;
import DasboardService.HospitalEvents;
import Patient.Patient;
import Patient.PatientBuilder;
import Patient.PatientFileManager;
import Patient.PatientManager;
import TimeManager.AllTimeManager;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for EmergencyContact, Patient, PatientBuilder, PatientManager, and PatientFileManager.
 */
public class PatientsTests {

    private static Patient makePatient(String first, String last, String phone, String address,
            int day, int month, int year, String ecName, String ecPhone, String explicitId) {
        EmergencyContact ec = new EmergencyContactBuilder()
                .setContactName(ecName)
                .setContactNumber(ecPhone)
                .build();
        PatientBuilder builder = new PatientBuilder()
                .setPatientFirstName(first)
                .setPatientLastName(last)
                .setPatientPhone(phone)
                .setPatientAddress(address)
                .setPatientDay(day)
                .setPatientMonth(month)
                .setPatientYear(year)
                .setPatientEmergencyContact(ec);
        if (explicitId != null) {
            return builder.setPatientId(explicitId).buildoldPatient();
        }
        return builder.buildnewPatient();
    }

    public static int[] runAll() {
        TestAssert.beginSuite("Patients");

        ArrayList<Patient> savedPatients = new ArrayList<>(PatientManager.getPatients());
        int savedCount = Patient.getPatientCount();
        byte[] csvBackup = TestAssert.backupPatientsCsv();
        List<String> createdIds = new ArrayList<>();

        try {
            PatientManager.getPatients().clear();
            Patient.setPatientCount(100);

            TestAssert.runTest("EmergencyContactBuilder sets name and phone", () -> {
                EmergencyContact ec = new EmergencyContactBuilder()
                        .setContactName("Sara Ali")
                        .setContactNumber("01012345678")
                        .build();
                TestAssert.assertEquals("Sara Ali", ec.getContactname(), "Emergency contact name");
                TestAssert.assertEquals("01012345678", ec.getContactNumber(), "Emergency contact number");
            });

            TestAssert.runTest("PatientBuilder.buildnewPatient assigns ID, computes age, publishes event", () -> {
                List<Events> received = new ArrayList<>();
                DataChangeListener listener = received::add;
                HospitalEvents.subscribe(listener);
                try {
                    Patient p = makePatient("Omar", "Hassan", "01000000001", "12 Nile St",
                            15, 5, 2000, "Mona Hassan", "01000000002", null);
                    createdIds.add(p.getPatientId());

                    TestAssert.assertEquals("P-100", p.getPatientId(), "Generated patient ID");
                    TestAssert.assertEquals(101, Patient.getPatientCount(), "Patient count incremented");
                    TestAssert.assertEquals(AllTimeManager.getYear() - 2000, p.getPatientAge(), "Calculated age");
                    TestAssert.assertEquals(1, received.size(), "Event published on new patient");
                    TestAssert.assertTrue(received.get(0).hasLevel(Events.LEVEL_ACTIVITY), "Has LEVEL_ACTIVITY");
                    TestAssert.assertTrue(received.get(0).hasLevel(Events.LEVEL_COUNTERS), "Has LEVEL_COUNTERS");
                } finally {
                    HospitalEvents.unsubscribe(listener);
                }
            });

            TestAssert.runTest("PatientBuilder.buildoldPatient keeps explicit ID without event", () -> {
                List<Events> received = new ArrayList<>();
                DataChangeListener listener = received::add;
                HospitalEvents.subscribe(listener);
                try {
                    Patient p = makePatient("Laila", "Nour", "01000000003", "5 Cairo Rd",
                            1, 1, 1995, "Tarek Nour", "01000000004", "P-500");
                    createdIds.add(p.getPatientId());

                    TestAssert.assertEquals("P-500", p.getPatientId(), "Explicit patient ID preserved");
                    TestAssert.assertEquals(0, received.size(), "No event published for loaded patient");
                } finally {
                    HospitalEvents.unsubscribe(listener);
                }
            });

            TestAssert.runTest("PatientManager add, searchById, getPatientIndex, getNumPatients", () -> {
                PatientManager.getPatients().clear();
                Patient p1 = makePatient("Ali", "Kamal", "01111111111", "Addr 1",
                        10, 3, 1990, "EC1", "01222222222", "P-901");
                Patient p2 = makePatient("Nadia", "Sami", "01111111112", "Addr 2",
                        20, 7, 1985, "EC2", "01222222223", "P-902");
                createdIds.add(p1.getPatientId());
                createdIds.add(p2.getPatientId());

                PatientManager.addPatient(p1);
                PatientManager.addPatient(p2);

                TestAssert.assertEquals(2, PatientManager.getNumPatients(), "Patient count");
                TestAssert.assertEquals(0, PatientManager.getPatientIndex(p1), "Index of p1");
                TestAssert.assertEquals(1, PatientManager.getPatientIndex(p2), "Index of p2");
                TestAssert.assertNotNull(PatientManager.searchById("P-902"), "Find existing patient");
                TestAssert.assertEquals("Nadia", PatientManager.searchById("P-902").getPatientFirstName(), "First name");
                TestAssert.assertNull(PatientManager.searchById("P-DOES-NOT-EXIST"), "Missing patient returns null");
            });

            TestAssert.runTest("PatientManager deletePatient and deletePatientByID", () -> {
                TestAssert.assertFalse(PatientManager.deletePatient(null), "Deleting null returns false");
                TestAssert.assertFalse(PatientManager.deletePatientByID("P-MISSING"), "Deleting missing returns false");
                TestAssert.assertTrue(PatientManager.deletePatientByID("P-901"), "Deleting existing returns true");
                TestAssert.assertEquals(1, PatientManager.getNumPatients(), "Count after delete");
                TestAssert.assertNull(PatientManager.searchById("P-901"), "Deleted patient not found");
            });

            TestAssert.runTest("Patient.setPatientAge recalculates after year change", () -> {
                Patient p = PatientManager.searchById("P-902");
                p.setPatientYear(2005);
                p.setPatientAge();
                TestAssert.assertEquals(AllTimeManager.getYear() - 2005, p.getPatientAge(), "Recalculated age");
            });

            TestAssert.runTest("PatientFileManager saveAllPatients and loadPatientDetails round-trip", () -> {
                PatientManager.getPatients().clear();
                Patient p = makePatient("Youssef", "Adel", "01555555555", "Alexandria",
                        9, 11, 1998, "Karim Adel", "01666666666", "P-777");
                createdIds.add(p.getPatientId());
                PatientManager.getPatients().add(p);

                TestAssert.assertTrue(PatientFileManager.saveAllPatients(), "saveAllPatients returns true");

                PatientManager.getPatients().clear();
                Patient.setPatientCount(0);
                PatientFileManager.loadPatientDetails();

                Patient loaded = PatientManager.searchById("P-777");
                TestAssert.assertNotNull(loaded, "Loaded patient found by ID");
                TestAssert.assertEquals("Youssef", loaded.getPatientFirstName(), "Loaded first name");
                TestAssert.assertEquals("Adel", loaded.getPatientLastName(), "Loaded last name");
                TestAssert.assertEquals("Alexandria", loaded.getPatientAddress(), "Loaded address");
                TestAssert.assertEquals("Karim Adel", loaded.getPatientEmergencyContact().getContactname(), "Loaded EC name");
                TestAssert.assertEquals(778, Patient.getPatientCount(), "Patient count updated from loaded ID");
            });

        } finally {
            PatientManager.setPatients(savedPatients);
            Patient.setPatientCount(savedCount);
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
