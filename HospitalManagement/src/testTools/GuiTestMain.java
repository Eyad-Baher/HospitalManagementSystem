package TestTools;

import Appointments.Appointment;
import Appointments.AppointmentFileManager;
import Appointments.AppointmentManager;
import DasboardService.Events;
import DasboardService.HospitalEvents;
import GUIScreens.MainFrame;
import Patient.Patient;
import Patient.PatientFileManager;
import Patient.PatientManager;
import PatientQueue.QueueManager;
import Pharmacy.PharmacyManager;
import TimeManager.AllTimeManager;
import java.awt.EventQueue;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

/**
 * GUI test launcher for HospitalManagement.
 *
 * Loads Patients/PatientsData.csv, Patients/<id>/appointments.csv, medications.csv,
 * and prescriptions.csv, puts up to 3 of today's BOOKED appointments into the live
 * waiting queue (without overwriting your CSV files on disk), and opens MainFrame
 * together with the DashboardTester control panel.
 *
 * Nothing is saved automatically when the window closes (no shutdown hook).
 */
public class GuiTestMain {

    private static void seedLiveQueueWithoutModifyingCsv() {
        int day = AllTimeManager.getDay();
        int month = AllTimeManager.getMonth();
        int year = AllTimeManager.getYear();

        ArrayList<Appointment> todaysBooked = new ArrayList<>();
        for (Appointment a : AppointmentManager.getByDay(day, month, year)) {
            if ("BOOKED".equals(a.getAppointmentStatus().name())) {
                todaysBooked.add(a);
            }
        }
        todaysBooked.sort(Comparator.comparingInt(Appointment::getHour)
                .thenComparingInt(Appointment::getMinute));

        // Leave at least 2 BOOKED appointments untouched so the "Check in" button can be tested too.
        int toCheckIn = Math.max(0, Math.min(3, todaysBooked.size() - 2));
        if (toCheckIn == 0) {
            return;
        }

        // Snapshot those patients' CSV files so QueueManager.checkIn doesn't alter the sample CSVs.
        Map<Path, byte[]> csvSnapshots = new HashMap<>();
        for (int i = 0; i < toCheckIn; i++) {
            Path p = Path.of("Patients", todaysBooked.get(i).getPatientID(), "appointments.csv");
            try {
                if (Files.exists(p)) {
                    csvSnapshots.put(p, Files.readAllBytes(p));
                }
            } catch (IOException ignored) {
            }
        }

        int[] priorities = {1, 2, 3}; // Emergency, Urgent, Normal
        int nowHour = AllTimeManager.getHour();
        int nowMin = AllTimeManager.getMinute();

        for (int i = 0; i < toCheckIn; i++) {
            Appointment a = todaysBooked.get(i);
            Patient p = PatientManager.searchById(a.getPatientID());
            if (p != null) {
                QueueManager.checkIn(p, a, nowHour, nowMin, priorities[i]);
            }
        }

        // Restore original sample CSV files on disk.
        for (Map.Entry<Path, byte[]> entry : csvSnapshots.entrySet()) {
            try {
                Files.write(entry.getKey(), entry.getValue());
            } catch (IOException ignored) {
            }
        }
    }

    private static void printLoadedSummary() {
        LocalDate today = LocalDate.now();
        int todayCount = AppointmentManager.getByDay(
                today.getDayOfMonth(), today.getMonthValue(), today.getYear()).size();

        System.out.println("=== HospitalManagement GUI Test Launcher ===");
        System.out.println("Working directory : " + Path.of("").toAbsolutePath());
        System.out.println("Patients loaded   : " + PatientManager.getNumPatients());
        System.out.println("Appointments      : " + AppointmentManager.getNumAppointments()
                + " (" + todayCount + " on today's date " + today + ")");
        System.out.println("Medications       : " + PharmacyManager.getMedications().size());
        System.out.println("Prescriptions     : " + PharmacyManager.getPrescriptions().size());
        System.out.println("Live queue waiting: " + QueueManager.countWaiting());
        System.out.println("Tip: Sample CSV appointments/prescriptions use 2026-12-19, 2026-12-20, 2026-12-21.");
        System.out.println("     Check those dates in the Reports tab if today is a different date.");
        System.out.println("Note: No shutdown hook registered — sample CSVs are preserved on exit.");
    }

    public static void main(String[] args) {
        // 1. Load patients
        PatientFileManager.loadPatientDetails();
        // 2. Load appointments (needs patients, doctors, departments)
        AppointmentFileManager.loadAll();
        // 3. Load pharmacy medications & prescriptions (for Dashboard revenue & Reports)
        PharmacyManager.load();
        // 4. Put 3 today BOOKED appointments into the live queue (Emergency, Urgent, Normal)
        seedLiveQueueWithoutModifyingCsv();

        printLoadedSummary();

        // 5. Open MainFrame + DashboardTester control panel (no auto-save shutdown hook)
        EventQueue.invokeLater(() -> {
            HospitalEvents.publish(new Events("GUI test session started",
                    Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
            new MainFrame().setVisible(true);
            new DashboardTester().setVisible(true);
        });
    }
}
