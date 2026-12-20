package TestTools;

import Contacts.EmergencyContactBuilder;
import GUIScreens.MainFrame;
import Patient.Patient;
import Patient.PatientBuilder;
import Patient.PatientFileManager;
import Patient.PatientManager;
import java.awt.EventQueue;

/**
 * Unified test entry point for the Hospital Management program.
 *
 * Run with no arguments to execute all automated test suites:
 *   Patients, Appointments, QueueManager, Dashboard, and Reports.
 *
 * Run with "--gui" to open MainFrame + DashboardTester pre-loaded with
 * in-memory sample data (nothing is saved to CSV on close).
 */
public class ProgramTestMain {

    private static void seedDemoPatientsIfEmpty() {
        if (!PatientManager.getPatients().isEmpty()) {
            return;
        }
        String[][] demo = {
            {"Ahmed", "Hassan", "01011110001", "Cairo", "12", "4", "1990"},
            {"Sara", "Mahmoud", "01011110002", "Giza", "3", "9", "1988"},
            {"Omar", "Khaled", "01011110003", "Alexandria", "25", "1", "1995"},
            {"Mona", "Tarek", "01011110004", "Mansoura", "18", "7", "1982"},
            {"Youssef", "Nabil", "01011110005", "Tanta", "7", "11", "2001"},
            {"Nour", "Adel", "01011110006", "Aswan", "30", "5", "1993"},
            {"Karim", "Sami", "01011110007", "Luxor", "14", "2", "1979"},
            {"Laila", "Fathy", "01011110008", "Ismailia", "9", "12", "1997"}
        };
        for (int i = 0; i < demo.length; i++) {
            String[] d = demo[i];
            Patient p = new PatientBuilder()
                    .setPatientId("P-" + (i + 1))
                    .setPatientFirstName(d[0])
                    .setPatientLastName(d[1])
                    .setPatientPhone(d[2])
                    .setPatientAddress(d[3])
                    .setPatientDay(Integer.parseInt(d[4]))
                    .setPatientMonth(Integer.parseInt(d[5]))
                    .setPatientYear(Integer.parseInt(d[6]))
                    .setPatientEmergencyContact(new EmergencyContactBuilder()
                            .setContactName("Emergency " + d[0])
                            .setContactNumber("0120000000" + i)
                            .build())
                    .buildoldPatient();
            PatientManager.getPatients().add(p);
        }
        Patient.setPatientCount(demo.length + 1);
    }

    public static void launchGuiTester() {
        PatientFileManager.loadPatientDetails();
        seedDemoPatientsIfEmpty();
        DashboardTestData.loadSample();
        EventQueue.invokeLater(() -> {
            new MainFrame().setVisible(true);
            new DashboardTester().setVisible(true);
        });
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--gui".equalsIgnoreCase(args[0])) {
            launchGuiTester();
            return;
        }

        TestAssert.resetTotals();
        System.out.println("Running HospitalManagement Test Suites...");

        PatientsTests.runAll();
        AppointmentsTests.runAll();
        QueueManagerTests.runAll();
        DashboardTests.runAll();
        ReportsTests.runAll();

        int passed = TestAssert.getTotalPassed();
        int failed = TestAssert.getTotalFailed();

        System.out.println("\n=========================================");
        System.out.printf("  TOTAL: %d passed, %d failed%n", passed, failed);
        System.out.println("=========================================");
        System.out.println("Tip: run with --gui to launch MainFrame + DashboardTester with sample data.");

        if (failed > 0) {
            System.exit(1);
        }
    }
}
