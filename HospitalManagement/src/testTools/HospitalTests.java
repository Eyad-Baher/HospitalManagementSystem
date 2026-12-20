package TestTools;

import Appointments.Appointment;
import Appointments.AppointmentFileManager;
import Appointments.AppointmentManager;
import AppointmentState.State;
import Contacts.EmergencyContactBuilder;
import DasboardService.Events;
import DasboardService.HospitalEvents;
import Departments.Department;
import Departments.DepartmentManager;
import Doctors.Doctor;
import Doctors.DoctorManager;
import GUIScreens.MainFrame;
import Patient.Patient;
import Patient.PatientBuilder;
import Patient.PatientFileManager;
import Patient.PatientManager;
import PatientQueue.PatientSlot;
import PatientQueue.QueueManager;
import Pharmacy.PharmacyFileManager;
import Pharmacy.PharmacyManager;
import Pharmacy.Prescription;
import Validations.FrontValidation;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

/**
 * TEST ONLY. One-click test of patients, appointments, queue, dashboard and GUI.
 *
 * HOW TO RUN
 *   1. Run TestDataGenerator, then copy testdata/Patients, testdata/medications.csv
 *      and testdata/prescriptions.csv into the program's working folder.
 *   2. Right click this file -> Run File. Read the Output window.
 *
 * SAFETY
 *   It refuses to run unless Patients/PatientsData.csv is the generated test data
 *   (first patient must be P-0 Mona Hassan), because the managers save to disk
 *   while testing. When it finishes it rewrites the test patient and appointment
 *   files, so the folder is back to its starting state.
 *
 * Doctor and Department are still stubs in the project. This class uses fake
 * ones (only an id) wherever it needs them, and it tells you if the real
 * file loader cannot work yet.
 */
public class HospitalTests {

    static int passed = 0, failed = 0, skipped = 0;
    static final LocalDate TODAY = LocalDate.now();

    // ---------- tiny test helpers ----------
    static void section(String name) {
        System.out.println();
        System.out.println("=== " + name + " ===");
    }

    static void check(String name, boolean ok) {
        check(name, ok, "");
    }

    static void check(String name, boolean ok, String detail) {
        if (ok) {
            passed++;
            System.out.println("  PASS  " + name);
        } else {
            failed++;
            System.out.println("  FAIL  " + name + (detail.isEmpty() ? "" : "   -> " + detail));
        }
    }

    static void skip(String name, String why) {
        skipped++;
        System.out.println("  SKIP  " + name + "   -> " + why);
    }

    static void info(String text) {
        System.out.println("  info  " + text);
    }

    interface Body {
        void run() throws Exception;
    }

    /** Runs one section; an unexpected exception becomes a FAIL instead of killing the whole run. */
    static void guard(String name, Body b) {
        try {
            b.run();
        } catch (Throwable t) {
            Throwable root = t;
            while (root.getCause() != null) {
                root = root.getCause();
            }
            check(name + " (no exception)", false, root.toString());
            t.printStackTrace(System.out);
        }
    }

    // ---------- fake doctors / departments ----------
    static final Map<String, Doctor> doctors = new HashMap<>();
    static final Map<String, Department> departments = new HashMap<>();

    static Doctor doc(String id) {
        return doctors.computeIfAbsent(id, k -> new Doctor() {
            @Override
            public String getDoctorId() {
                return k;
            }
        });
    }

    static Department dep(String id) {
        return departments.computeIfAbsent(id, k -> new Department() {
            @Override
            public String getDepartmentId() {
                return k;
            }
        });
    }

    // ---------- component-tree helpers ----------
    static void collect(Component c, List<Component> out) {
        out.add(c);
        if (c instanceof Container) {
            for (Component k : ((Container) c).getComponents()) {
                collect(k, out);
            }
        }
    }

    static List<Component> all(Component root) {
        List<Component> out = new ArrayList<>();
        collect(root, out);
        return out;
    }

    static Object field(Object o, String name) throws Exception {
        java.lang.reflect.Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    static void flushEdt() throws Exception {
        for (int i = 0; i < 3; i++) {
            SwingUtilities.invokeAndWait(() -> {
            });
        }
    }

    static double num(String s) {
        return Double.parseDouble(s.replace(',', '.').trim());
    }

    static int countToday(String status) {
        int n = 0;
        for (Appointment a : AppointmentManager.getByDay(TODAY.getDayOfMonth(), TODAY.getMonthValue(), TODAY.getYear())) {
            if (a.getAppointmentStatus().name().equals(status)) {
                n++;
            }
        }
        return n;
    }

    // ================= main =================
    static MainFrame frame;

    public static void main(String[] args) throws Exception {
        if (!isTestData()) {
            System.out.println("STOPPED: Patients/PatientsData.csv is not the generated test data.");
            System.out.println("Run TestDataGenerator and copy the Patients folder, medications.csv and");
            System.out.println("prescriptions.csv into this folder first. Nothing was changed.");
            return;
        }
        System.out.println("Hospital tests, date " + TODAY);
        try {
            guard("patients", HospitalTests::testPatients);
            guard("load pharmacy + appointments", HospitalTests::loadRest);
            guard("dashboard (fresh data)", HospitalTests::testDashboardFresh);
            guard("gui screens", HospitalTests::testGui);
            guard("appointments", HospitalTests::testAppointments);
            guard("queue", HospitalTests::testQueue);
            guard("dashboard (after changes)", HospitalTests::testDashboardLive);
        } finally {
            restoreFiles();
            System.out.println();
            System.out.println("==============================================");
            System.out.println(" RESULT: " + passed + " passed, " + failed + " failed, " + skipped + " skipped");
            System.out.println("==============================================");
            if (frame != null) {
                frame.dispose();
            }
            System.exit(failed == 0 ? 0 : 1);
        }
    }

    static boolean isTestData() {
        try {
            Path p = Path.of("Patients", "PatientsData.csv");
            if (!Files.exists(p)) {
                return false;
            }
            List<String> lines = Files.readAllLines(p);
            return !lines.isEmpty() && lines.get(0).startsWith("P-0,Mona,Hassan,");
        } catch (Exception e) {
            return false;
        }
    }

    static void restoreFiles() {
        try {
            TestDataGenerator.appNo = 0;
            TestDataGenerator.writePatients(Path.of("."));
            TestDataGenerator.writeAppointments(Path.of("."), TODAY);
            // stray folders created while adding the temporary patient
            Files.deleteIfExists(Path.of("Patients", "P-11", "appointments.csv"));   // created by the booking test
            Files.deleteIfExists(Path.of("Patients", "P-12"));
            Files.deleteIfExists(Path.of("Patients\\P-12"));
            System.out.println("(test patient + appointment files restored)");
        } catch (Exception e) {
            System.out.println("(could not restore test files: " + e + ")");
        }
    }

    // ================= 1. PATIENTS =================
    static void testPatients() throws Exception {
        section("PATIENTS");
        List<String> original = Files.readAllLines(Path.of("Patients", "PatientsData.csv"));

        PatientFileManager.loadPatientDetails();
        check("loads 12 patients from csv", PatientManager.getNumPatients() == 12,
                "got " + PatientManager.getNumPatients());

        Patient p0 = PatientManager.searchById("P-0");
        check("P-0 found", p0 != null);
        if (p0 != null) {
            check("P-0 name Mona Hassan", p0.getPatientFirstName().equals("Mona") && p0.getPatientLastName().equals("Hassan"));
            check("P-0 phone", p0.getPatientPhone().equals("01012345678"));
            check("P-0 date of birth 14/3/1990",
                    p0.getPatientDay() == 14 && p0.getPatientMonth() == 3 && p0.getPatientYear() == 1990);
            check("P-0 age = this year - 1990", p0.getPatientAge() == TODAY.getYear() - 1990, "got " + p0.getPatientAge());
            check("P-0 emergency contact", p0.getPatientEmergencyContact().getContactname().equals("Ali Hassan")
                    && p0.getPatientEmergencyContact().getContactNumber().equals("01099887766"));
        }
        Patient p11 = PatientManager.searchById("P-11");
        check("P-11 blank emergency phone is kept as empty text",
                p11 != null && p11.getPatientEmergencyContact().getContactNumber().isEmpty());
        check("search unknown id returns null", PatientManager.searchById("P-99") == null);
        check("next generated id is P-12", Patient.generatePatientID().equals("P-12"), "got " + Patient.generatePatientID());

        // add then delete, file must go 12 -> 13 -> 12 lines and end identical
        Patient np = new PatientBuilder()
                .setPatientFirstName("Test").setPatientLastName("Person")
                .setPatientPhone("01000000000").setPatientAddress("1 Test Street")
                .setPatientDay(5).setPatientMonth(5).setPatientYear(2000)
                .setPatientEmergencyContact(new EmergencyContactBuilder().setContactName("Tester").setContactNumber("01000000001").build())
                .buildnewPatient();
        check("new patient gets id P-12", np.getPatientId().equals("P-12"), "got " + np.getPatientId());
        PatientManager.addPatient(np);
        List<String> afterAdd = Files.readAllLines(Path.of("Patients", "PatientsData.csv"));
        check("add saves to csv (13 lines)", afterAdd.size() == 13, "got " + afterAdd.size());
        check("added patient is searchable", PatientManager.searchById("P-12") != null);
        check("delete existing patient returns true", PatientManager.deletePatientByID("P-12"));
        check("delete unknown patient returns false", !PatientManager.deletePatientByID("P-12"));
        List<String> afterDel = Files.readAllLines(Path.of("Patients", "PatientsData.csv"));
        check("delete saves to csv, file identical to start", afterDel.equals(original));
        check("patient count back to 12", PatientManager.getNumPatients() == 12);

        // validation (only the cases that do not open a message dialog)
        check("validateName accepts Ali", FrontValidation.validateName("Ali"));
        check("validateName rejects Al1", !FrontValidation.validateName("Al1"));
        check("validateNums accepts 12.5", FrontValidation.validateNums("12.5"));
        check("validateNums rejects -1", !FrontValidation.validateNums("-1"));
        check("validateNums rejects abc", !FrontValidation.validateNums("abc"));
        check("validatePhoneNumber accepts 01012345678", FrontValidation.validatePhoneNumber("01012345678"));
        check("validateAddress accepts a real address", FrontValidation.validateAddress("12 Corniche St"));
        check("validateDateOfBirth accepts 14/3/1990", FrontValidation.validateDateOfBirth(14, 3, 1990));
        check("validateAge accepts 36", FrontValidation.validateAge("36"));
    }

    // ================= load pharmacy + appointments =================
    static boolean loaderWorks = false;

    static void loadRest() throws Exception {
        section("LOADING pharmacy + appointments");
        PharmacyFileManager.loadMedicationDetails();
        PharmacyFileManager.loadPrescriptionDetails();
        check("5 medications loaded", PharmacyManager.getMedications().size() == 5,
                "got " + PharmacyManager.getMedications().size());
        check("6 prescriptions loaded (items grouped by RX id)", PharmacyManager.getPrescriptions().size() == 6,
                "got " + PharmacyManager.getPrescriptions().size());

        String why = "";
        try {
            loaderWorks = DoctorManager.searchById("D-1") != null && DepartmentManager.searchById("DEP-1") != null;
            if (!loaderWorks) {
                why = "DoctorManager/DepartmentManager return null for D-1 / DEP-1";
            }
        } catch (UnsupportedOperationException ex) {
            why = "DoctorManager.searchById / DepartmentManager.searchById are not implemented yet";
        }

        if (loaderWorks) {
            AppointmentFileManager.loadAll();
            check("AppointmentFileManager loads 12 appointments", AppointmentManager.getNumAppointments() == 12,
                    "got " + AppointmentManager.getNumAppointments());
        } else {
            skip("AppointmentFileManager.loadAll()", why);
            info("using the same csv files with fake doctors/departments so the other tests can run");
            AppointmentManager.getAppointments().clear();
            for (Patient p : PatientManager.getPatients()) {
                Path f = Path.of("Patients", p.getPatientId(), "appointments.csv");
                if (!Files.exists(f)) {
                    continue;
                }
                p.getPatientAppointments().clear();
                for (String line : Files.readAllLines(f)) {
                    String[] s = line.split(",", -1);
                    State st = State.stateFromName(s[4].trim());
                    Appointment a = new Appointment(s[0], s[1], st, doc(s[2]), dep(s[3]),
                            Integer.parseInt(s[5]), Integer.parseInt(s[6]), Integer.parseInt(s[7]),
                            Integer.parseInt(s[8]), Integer.parseInt(s[9]));
                    Appointment.registerLoadedId(a.getAppointmentID());
                    p.getPatientAppointments().add(a);
                    AppointmentManager.addAppointment(a);
                }
            }
            check("12 appointments available for testing", AppointmentManager.getNumAppointments() == 12,
                    "got " + AppointmentManager.getNumAppointments());
        }
    }

    // ================= dashboard =================
    static Component dashboard() {
        for (Component c : all(frame)) {
            if (c.getClass().getSimpleName().equals("DasboardPanel")) {
                return c;
            }
        }
        return null;
    }

    static Map<String, String> counters(Component dash) {
        Map<String, String> m = new HashMap<>();
        Pattern pt = Pattern.compile("<center>(.*?)<br>(.*?)</center>");
        for (Component c : all(dash)) {
            if (c instanceof JLabel && ((JLabel) c).getText() != null) {
                Matcher mt = pt.matcher(((JLabel) c).getText());
                if (mt.find()) {
                    m.put(mt.group(1).trim(), mt.group(2).trim());
                }
            }
        }
        return m;
    }

    static JTable scheduleTable(Component dash) {
        try {
            return (JTable) field(dash, "todaysScheduleTable");
        } catch (Exception e) {
            return null;
        }
    }

    static JTable activityTable(Component dash) {
        try {
            return (JTable) field(dash, "recentActivityTable");
        } catch (Exception e) {
            return null;
        }
    }

    static boolean headless() {
        return GraphicsEnvironment.isHeadless();
    }

    static void testDashboardFresh() throws Exception {
        section("DASHBOARD with fresh data");
        if (headless()) {
            skip("dashboard", "no display (headless java)");
            return;
        }
        SwingUtilities.invokeAndWait(() -> frame = new MainFrame());
        flushEdt();
        Component dash = dashboard();
        check("MainFrame contains the DasboardPanel", dash != null);
        if (dash == null) {
            return;
        }
        Map<String, String> c = counters(dash);
        info("counters: " + c);
        check("Appointments = 7 (8 today minus 1 cancelled)", "7".equals(c.get("Appointments")), "got " + c.get("Appointments"));
        check("Patients Today = 3 (checked in + in progress + completed)", "3".equals(c.get("Patients Today")), "got " + c.get("Patients Today"));
        check("Waiting Queue = 0", "0".equals(c.get("Waiting Queue")), "got " + c.get("Waiting Queue"));
        check("Revenue Today = 143.00 (59 + 66 + 18)",
                c.get("Revenue Today") != null && Math.abs(num(c.get("Revenue Today")) - 143.0) < 0.001,
                "got " + c.get("Revenue Today"));

        JTable t = scheduleTable(dash);
        check("schedule table found", t != null);
        if (t != null) {
            check("schedule has 8 rows (today only, tomorrow/yesterday excluded)", t.getRowCount() == 8, "got " + t.getRowCount());
            if (t.getRowCount() == 8) {
                String[] times = {"08:00", "09:30", "10:00", "11:30", "12:00", "13:30", "14:00", "15:00"};
                boolean sorted = true;
                for (int i = 0; i < 8; i++) {
                    if (!times[i].equals(String.valueOf(t.getValueAt(i, 0)))) {
                        sorted = false;
                    }
                }
                check("rows sorted by time 08:00 .. 15:00", sorted);
                check("first row is Mona Hassan, COMPLETED",
                        "Mona Hassan".equals(t.getValueAt(0, 2)) && "COMPLETED".equals(t.getValueAt(0, 4)),
                        t.getValueAt(0, 2) + " / " + t.getValueAt(0, 4));
                info("doctor and department columns show '-' (TODO in DasboardPanel until Doctor/Department are finished)");
            }
        }
    }

    // ================= GUI =================
    static String visibleCard(MainFrame f) {
        for (Component c : all(f)) {
            if (c instanceof Container && ((Container) c).getLayout() instanceof CardLayout) {
                for (Component k : ((Container) c).getComponents()) {
                    if (k.isVisible()) {
                        return k.getClass().getSimpleName();
                    }
                }
            }
        }
        return "?";
    }

    static void clickAndExpect(String button, String expectedPanel) {
        AbstractButton found = null;
        for (Component c : all(frame)) {
            if (c instanceof AbstractButton && button.equals(((AbstractButton) c).getText())) {
                found = (AbstractButton) c;
            }
        }
        if (found == null) {
            check("sidebar button '" + button + "' exists", false);
            return;
        }
        final AbstractButton fb = found;
        try {
            SwingUtilities.invokeAndWait(fb::doClick);
            flushEdt();
            String shown = visibleCard(frame);
            check("sidebar '" + button + "' shows " + expectedPanel, shown.equals(expectedPanel), "showing " + shown);
        } catch (Exception e) {
            check("sidebar '" + button + "' click", false, e.toString());
        }
    }

    interface Maker {
        Object make() throws Exception;
    }

    static void construct(String name, Maker m) {
        try {
            final Object[] holder = new Object[1];
            final Exception[] err = new Exception[1];
            SwingUtilities.invokeAndWait(() -> {
                try {
                    holder[0] = m.make();
                } catch (Exception e) {
                    err[0] = e;
                }
            });
            if (err[0] != null) {
                Throwable root = err[0];
                while (root.getCause() != null) {
                    root = root.getCause();
                }
                check(name + " opens without error", false, root.toString());
            } else {
                check(name + " opens without error", true);
                if (holder[0] instanceof java.awt.Window) {
                    ((java.awt.Window) holder[0]).dispose();
                }
            }
        } catch (Exception e) {
            check(name + " opens without error", false, e.toString());
        }
    }

    static void testGui() throws Exception {
        section("GUI screens");
        if (headless() || frame == null) {
            skip("gui", "no display (headless java) or MainFrame not created");
            return;
        }
        clickAndExpect("Patients", "PatientsPanel");
        // patients table
        for (Component c : all(frame)) {
            if (c.getClass().getSimpleName().equals("PatientsPanel")) {
                JTable t = null;
                for (Component k : all(c)) {
                    if (k instanceof JTable) {
                        t = (JTable) k;
                    }
                }
                check("Patients table shows the 12 patients", t != null && t.getRowCount() == 12,
                        t == null ? "no table" : "rows: " + t.getRowCount());
            }
        }
        clickAndExpect("Appointments", "AppointmentsViewerPanel");
        for (Component c : all(frame)) {
            if (c.getClass().getSimpleName().equals("AppointmentsViewerPanel")) {
                JTable t = null;
                for (Component k : all(c)) {
                    if (k instanceof JTable) {
                        t = (JTable) k;
                    }
                }
                int filled = 0;
                if (t != null) {
                    for (int r = 0; r < t.getRowCount(); r++) {
                        if (t.getValueAt(r, 1) != null) {
                            filled++;
                        }
                    }
                }
                check("Appointments table lists the 12 appointments (needs to be wired to AppointmentManager)",
                        filled == 12, "filled rows: " + filled);
            }
        }
        clickAndExpect("Patient Queue", "PatientsQueuePanel");
        clickAndExpect("Reports", "ReportsPanel");
        clickAndExpect("Over-View", "DasboardPanel");

        construct("PatientInfoWindow", () -> new GUIScreens.PatientInfoWindow());
        construct("BookingWindow", () -> new AppointmentGUI.BookingWindow());
        construct("RescheduleWindow", () -> new GUIScreens.RescheduleWindow(null, false));
        construct("ModifyPatientScreen", () -> new GUIScreens.ModifyPatientScreen(null, false, PatientManager.searchById("P-0")));
        construct("AppointmentsPanel (booking form)", () -> new GUIScreens.AppointmentsPanel());
        construct("PharmacyWindow", () -> new PharmacyGUI.PharmacyWindow());
    }

    // ================= 2. APPOINTMENTS =================
    static void testAppointments() throws Exception {
        section("APPOINTMENTS");
        check("total 12", AppointmentManager.getNumAppointments() == 12);
        check("COMPLETED = 2", AppointmentManager.countByStatus("COMPLETED") == 2);
        check("IN_PROGRESS = 1", AppointmentManager.countByStatus("IN_PROGRESS") == 1);
        check("CHECKED_IN = 1", AppointmentManager.countByStatus("CHECKED_IN") == 1);
        check("CANCELLED = 1", AppointmentManager.countByStatus("CANCELLED") == 1);
        check("NO_SHOW = 1", AppointmentManager.countByStatus("NO_SHOW") == 1);
        check("BOOKED = 6", AppointmentManager.countByStatus("BOOKED") == 6, "got " + AppointmentManager.countByStatus("BOOKED"));
        check("getByDay(today) = 8",
                AppointmentManager.getByDay(TODAY.getDayOfMonth(), TODAY.getMonthValue(), TODAY.getYear()).size() == 8);
        check("getByPatient(P-0) = 2", AppointmentManager.getByPatient("P-0").size() == 2);
        check("getByWeek(today) = 9 (8 today + tomorrow, the +7 day one excluded)",
                AppointmentManager.getByWeek(TODAY).size() == 9, "got " + AppointmentManager.getByWeek(TODAY).size());
        check("getByDoctorAndDay(D-1, today) = 3",
                AppointmentManager.getByDoctorAndDay("D-1", TODAY.getDayOfMonth(), TODAY.getMonthValue(), TODAY.getYear()).size() == 3);
        check("highest loaded id registered (next number is 13)", Appointment.getAppointNumber() == 12,
                "got " + Appointment.getAppointNumber());
        check("searchByID finds a loaded appointment", AppointmentManager.searchByID("A-1-" + TODAY.getDayOfMonth() + TODAY.getMonthValue() + TODAY.getYear()) != null);

        // state machine through the manager (tomorrow's P-9 appointment is BOOKED)
        Appointment a9 = AppointmentManager.getByPatient("P-9").get(0);
        String id9 = a9.getAppointmentID();
        check("start before check-in is refused", !AppointmentManager.start(id9));
        check("check-in BOOKED -> CHECKED_IN", AppointmentManager.checkIn(id9) && a9.getAppointmentStatus().name().equals("CHECKED_IN"));
        check("start -> IN_PROGRESS", AppointmentManager.start(id9) && a9.getAppointmentStatus().name().equals("IN_PROGRESS"));
        check("cancel while IN_PROGRESS is refused", !AppointmentManager.cancel(id9));
        check("reschedule while IN_PROGRESS is refused", !AppointmentManager.reschedule(id9, 1, 1, 2030, 9, 0));
        check("complete -> COMPLETED", AppointmentManager.complete(id9) && a9.getAppointmentStatus().name().equals("COMPLETED"));
        check("nothing works on COMPLETED", !AppointmentManager.checkIn(id9) && !AppointmentManager.cancel(id9));
        check("unknown id is refused", !AppointmentManager.cancel("A-999-1") && AppointmentManager.getLastError().contains("not found"));

        Appointment a10 = AppointmentManager.getByPatient("P-10").get(0);
        check("complete on BOOKED is refused", !a10.completeAppointment());
        check("BOOKED -> NO_SHOW", a10.markNoShow() && a10.getAppointmentStatus().name().equals("NO_SHOW"));
        check("NO_SHOW can check in again", a10.checkInAppointment());

        // booking rules
        LocalDate x = TODAY.plusDays(3);
        Appointment b1 = AppointmentManager.book("P-11", doc("D-1"), dep("DEP-1"), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 10, 0);
        check("book a valid slot", b1 != null, AppointmentManager.getLastError());
        if (b1 != null) {
            check("new id continues numbering (A-13-...)", b1.getAppointmentID().startsWith("A-13-"), b1.getAppointmentID());
            check("booked appointment is in the patient's list", PatientManager.searchById("P-11").getPatientAppointments().contains(b1));
            check("booked appointment is in AppointmentManager", AppointmentManager.searchByID(b1.getAppointmentID()) == b1);
            check("booking saved to Patients/P-11/appointments.csv",
                    Files.exists(Path.of("Patients", "P-11", "appointments.csv"))
                    && Files.readString(Path.of("Patients", "P-11", "appointments.csv")).contains(b1.getAppointmentID()));
        }
        check("same doctor + same slot refused",
                AppointmentManager.book("P-10", doc("D-1"), dep("DEP-1"), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 10, 0) == null
                && AppointmentManager.getLastError().equals("Slot already booked"), AppointmentManager.getLastError());
        check("different doctor, same slot is allowed",
                AppointmentManager.book("P-10", doc("D-2"), dep("DEP-2"), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 10, 0) != null);
        check("booking in the past refused",
                AppointmentManager.book("P-11", doc("D-1"), dep("DEP-1"), 1, 1, 2020, 9, 0) == null
                && AppointmentManager.getLastError().equals("Cannot book in the past"), AppointmentManager.getLastError());
        check("31 February refused",
                AppointmentManager.book("P-11", doc("D-1"), dep("DEP-1"), 31, 2, TODAY.getYear() + 1, 9, 0) == null
                && AppointmentManager.getLastError().equals("Invalid date or time"), AppointmentManager.getLastError());
        check("hour 25 refused",
                AppointmentManager.book("P-11", doc("D-1"), dep("DEP-1"), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 25, 0) == null);
        check("unknown patient refused",
                AppointmentManager.book("P-99", doc("D-1"), dep("DEP-1"), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 9, 0) == null
                && AppointmentManager.getLastError().equals("Patient not found"));
        check("missing doctor refused",
                AppointmentManager.book("P-11", null, dep("DEP-1"), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 9, 0) == null
                && AppointmentManager.getLastError().equals("Doctor not found"));

        // cancel frees the slot
        if (b1 != null) {
            check("cancel a BOOKED appointment", AppointmentManager.cancel(b1.getAppointmentID()));
            check("cancel again is refused", !AppointmentManager.cancel(b1.getAppointmentID()));
            check("cancelled slot can be booked again",
                    AppointmentManager.book("P-9", doc("D-1"), dep("DEP-1"), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 10, 0) != null);
        }

        // reschedule
        Appointment r = AppointmentManager.book("P-8", doc("D-1"), dep("DEP-1"), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 11, 0);
        if (r != null) {
            check("reschedule onto a taken slot refused",
                    !AppointmentManager.reschedule(r.getAppointmentID(), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 10, 0));
            check("reschedule to a free slot works",
                    AppointmentManager.reschedule(r.getAppointmentID(), x.getDayOfMonth(), x.getMonthValue(), x.getYear(), 12, 30)
                    && r.getHour() == 12 && r.getMinute() == 30);
            check("reschedule to the past refused", !AppointmentManager.reschedule(r.getAppointmentID(), 1, 1, 2020, 9, 0));
        } else {
            check("book for reschedule test", false, AppointmentManager.getLastError());
        }

        // file round trip through the real file manager (only if doctors/departments can be looked up)
        if (loaderWorks) {
            int before = AppointmentManager.getNumAppointments();
            AppointmentFileManager.saveAll();
            AppointmentFileManager.loadAll();
            check("save then reload keeps every appointment", AppointmentManager.getNumAppointments() == before,
                    before + " -> " + AppointmentManager.getNumAppointments());
        } else {
            skip("save then reload round trip", "needs DoctorManager/DepartmentManager");
        }
    }

    // ================= 3. QUEUE =================
    static Patient pat(String id) {
        return PatientManager.searchById(id);
    }

    static Appointment todayBooked(String patientId) {
        for (Appointment a : AppointmentManager.getByPatient(patientId)) {
            if (a.getDay() == TODAY.getDayOfMonth() && a.getMonth() == TODAY.getMonthValue() && a.getYear() == TODAY.getYear()) {
                return a;
            }
        }
        return null;
    }

    static void testQueue() throws Exception {
        section("QUEUE");
        Appointment a4 = todayBooked("P-4");   // BOOKED, doctor D-2
        Appointment a5 = todayBooked("P-5");   // BOOKED, doctor D-3
        Appointment a7 = todayBooked("P-7");   // BOOKED, doctor D-2
        Appointment a3 = todayBooked("P-3");   // CANCELLED

        check("check-in with the wrong patient refused", QueueManager.checkIn(pat("P-0"), a4, 12, 0, 2) == null);
        check("check-in of a CANCELLED appointment refused", QueueManager.checkIn(pat("P-3"), a3, 12, 0, 2) == null);
        check("refused check-ins leave appointment untouched", a4.getAppointmentStatus().name().equals("BOOKED")
                && a3.getAppointmentStatus().name().equals("CANCELLED"));
        check("nothing waiting yet", QueueManager.countWaiting() == 0);

        PatientSlot s4 = QueueManager.checkIn(pat("P-4"), a4, 12, 0, 2);   // arrives first, normal priority
        PatientSlot s7 = QueueManager.checkIn(pat("P-7"), a7, 12, 5, 1);   // arrives later, urgent
        PatientSlot s5 = QueueManager.checkIn(pat("P-5"), a5, 12, 10, 2);  // other doctor
        check("three patients checked in", s4 != null && s7 != null && s5 != null);
        if (s4 == null || s7 == null || s5 == null) {
            return;
        }
        check("check-in moves appointment to CHECKED_IN", a4.getAppointmentStatus().name().equals("CHECKED_IN"));
        check("countWaiting = 3", QueueManager.countWaiting() == 3, "got " + QueueManager.countWaiting());
        check("tokens are unique", !s4.getPatientSlotToken().equals(s7.getPatientSlotToken()));
        check("getWaiting(D-2) has 2, getWaiting(D-3) has 1",
                QueueManager.getWaiting("D-2").size() == 2 && QueueManager.getWaiting("D-3").size() == 1);
        check("waiting order: urgent (priority 1) before earlier normal one",
                QueueManager.getWaiting("D-2").get(0) == s7);
        check("startConsultation on someone not called yet is refused", !QueueManager.startConsultation(s4));

        PatientSlot called = QueueManager.callNext("D-2");
        check("callNext(D-2) returns the urgent patient", called == s7);
        check("called patient leaves the waiting list", QueueManager.countWaiting() == 2 && QueueManager.countCalled() == 1);
        check("start consultation -> appointment IN_PROGRESS",
                QueueManager.startConsultation(s7) && a7.getAppointmentStatus().name().equals("IN_PROGRESS")
                && QueueManager.countInConsultation() == 1 && QueueManager.countCalled() == 0);
        check("finish -> appointment COMPLETED",
                QueueManager.finish(s7) && a7.getAppointmentStatus().name().equals("COMPLETED") && QueueManager.countInConsultation() == 0);
        check("finish twice is refused", !QueueManager.finish(s7));

        PatientSlot second = QueueManager.callNext("D-2");
        check("callNext(D-2) returns the next patient", second == s4);
        check("no response -> appointment NO_SHOW",
                QueueManager.markNoResponse(s4) && a4.getAppointmentStatus().name().equals("NO_SHOW") && s4.isNotAnswered());
        check("callNext(D-2) on empty queue returns null", QueueManager.callNext("D-2") == null);
        check("callNext for unknown doctor returns null", QueueManager.callNext("D-404") == null);
        check("other doctor's queue untouched", QueueManager.getWaiting("D-3").size() == 1);
        check("callNext(D-3) returns P-5", QueueManager.callNext("D-3") == s5);
        check("end state: waiting 0, called 1", QueueManager.countWaiting() == 0 && QueueManager.countCalled() == 1);
    }

    // ================= dashboard after the changes =================
    static void testDashboardLive() throws Exception {
        section("DASHBOARD updates live after bookings / queue changes");
        if (headless() || frame == null) {
            skip("dashboard live", "no display (headless java) or MainFrame not created");
            return;
        }
        HospitalEvents.publish(new Events("Harness ping", Events.LEVEL_ACTIVITY, Events.LEVEL_SCHEDULE, Events.LEVEL_COUNTERS));
        flushEdt();
        Component dash = dashboard();
        Map<String, String> c = counters(dash);
        info("counters: " + c);

        // what the numbers must be, worked out from the lists, not from the panel
        int booked = 0;
        java.util.HashSet<String> arrived = new java.util.HashSet<>();
        int rows = 0;
        for (Appointment a : AppointmentManager.getByDay(TODAY.getDayOfMonth(), TODAY.getMonthValue(), TODAY.getYear())) {
            rows++;
            String s = a.getAppointmentStatus().name();
            if (!s.equals("CANCELLED")) {
                booked++;
            }
            if (s.equals("CHECKED_IN") || s.equals("IN_PROGRESS") || s.equals("COMPLETED")) {
                arrived.add(a.getPatientID());
            }
        }
        check("Appointments label = " + booked, String.valueOf(booked).equals(c.get("Appointments")), "got " + c.get("Appointments"));
        check("Patients Today label = " + arrived.size(), String.valueOf(arrived.size()).equals(c.get("Patients Today")), "got " + c.get("Patients Today"));
        check("Waiting Queue label = " + QueueManager.countWaiting(), String.valueOf(QueueManager.countWaiting()).equals(c.get("Waiting Queue")), "got " + c.get("Waiting Queue"));
        check("Revenue label unchanged 143.00", c.get("Revenue Today") != null && Math.abs(num(c.get("Revenue Today")) - 143.0) < 0.001, "got " + c.get("Revenue Today"));
        JTable t = scheduleTable(dash);
        check("schedule rows = " + rows, t != null && t.getRowCount() == rows, t == null ? "no table" : "got " + t.getRowCount());
        JTable act = activityTable(dash);
        check("recent activity shows the newest event first",
                act != null && act.getRowCount() > 0 && String.valueOf(act.getValueAt(0, 1)).contains("Harness ping"),
                act == null || act.getRowCount() == 0 ? "empty" : String.valueOf(act.getValueAt(0, 1)));
        check("recent activity holds the queue/booking events too", act != null && act.getRowCount() >= 5,
                act == null ? "no table" : "rows: " + act.getRowCount());

        // queue screen labels
        for (Component k : all(frame)) {
            if (k.getClass().getSimpleName().equals("PatientsQueuePanel")) {
                JLabel w = (JLabel) field(k, "waitingLabelCount");
                JLabel cl = (JLabel) field(k, "calledLabelCount");
                JLabel ic = (JLabel) field(k, "inConsultationLabelCount");
                check("Queue screen counts match the queue (waiting/called/in consultation)",
                        w.getText().equals("" + QueueManager.countWaiting())
                        && cl.getText().equals("" + QueueManager.countCalled())
                        && ic.getText().equals("" + QueueManager.countInConsultation()),
                        w.getText() + "/" + cl.getText() + "/" + ic.getText() + " vs "
                        + QueueManager.countWaiting() + "/" + QueueManager.countCalled() + "/" + QueueManager.countInConsultation());
            }
        }
    }
}