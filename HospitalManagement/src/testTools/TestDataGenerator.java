package TestTools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * TEST ONLY. Writes ready-made csv files in exactly the format your file
 * managers read, with dates built from TODAY so the dashboard always has
 * "today" appointments and sales to show.
 *
 * It writes into a separate folder (default "testdata") so it can never
 * overwrite your real data. Then copy what you need into the program's
 * working folder (the project folder in NetBeans):
 *
 *   testdata/Patients/...        -> Patients/...
 *   testdata/medications.csv     -> medications.csv
 *   testdata/prescriptions.csv   -> prescriptions.csv
 *
 * Run it:  right click this file in NetBeans -> Run File
 * Optional: pass another folder name as the first program argument.
 *
 * It uses no other project classes, so it has no side effects.
 */
public class TestDataGenerator {

    // fake doctor / department ids used in the appointment files
    // (DoctorManager / DepartmentManager must know these ids to load them)
    static final String[] DOCTORS = {"D-1", "D-2", "D-3"};
    static final String[] DEPARTMENTS = {"DEP-1", "DEP-2", "DEP-3"};

    // id, first, last, phone, address, day, month, year, emergency name, emergency phone
    static final String[][] PATIENTS = {
        {"Mona", "Hassan", "01012345678", "12 Corniche St Alexandria", "14", "3", "1990", "Ali Hassan", "01099887766"},
        {"Omar", "Ali", "01123456789", "5 Fouad St Alexandria", "2", "11", "1985", "Sara Ali", "01188776655"},
        {"Nour", "Samir", "01234567890", "33 Gleem Rd Alexandria", "21", "7", "2001", "Samir Nour", "01277665544"},
        {"Youssef", "Khaled", "01098765432", "8 Stanley Bridge Alexandria", "30", "1", "1978", "Huda Khaled", "01055443322"},
        {"Layla", "Ibrahim", "01111223344", "17 Sidi Gaber Alexandria", "9", "9", "1995", "Ibrahim Zaki", "01144332211"},
        {"Karim", "Mostafa", "01222334455", "90 Smouha Alexandria", "17", "5", "1969", "Dina Mostafa", "01233221100"},
        {"Hana", "Adel", "01033445566", "4 Mandara Alexandria", "25", "12", "2010", "Adel Fathy", "01022110099"},
        {"Tarek", "Nabil", "01144556677", "61 Miami Alexandria", "6", "4", "1992", "Rana Nabil", "01199001122"},
        {"Salma", "Gamal", "01255667788", "27 Roushdy Alexandria", "19", "8", "1988", "Gamal Salem", "01288990011"},
        {"Ziad", "Farouk", "01066778899", "3 Bahary Alexandria", "11", "2", "1975", "Mai Farouk", "01077889900"},
        {"Dina", "Sherif", "01177889900", "45 Agami Alexandria", "28", "10", "1999", "Sherif Anwar", "01166554433"},
        // blank emergency phone on purpose: tests the trailing empty field
        {"Amr", "Wahba", "01288990011", "72 Montaza Alexandria", "1", "6", "1983", "Heba Wahba", ""}
    };

    // id, name, category, stock, reorderLevel, unitPrice
    static final String[][] MEDS = {
        {"MED-0", "Paracetamol", "Painkiller", "200", "50", "12.0"},
        {"MED-1", "Amoxicillin", "Antibiotic", "80", "30", "35.0"},
        {"MED-2", "Ibuprofen", "Painkiller", "15", "40", "18.0"},      // below reorder level
        {"MED-3", "Omeprazole", "Stomach", "120", "25", "22.0"},
        {"MED-4", "Cetirizine", "Allergy", "0", "20", "9.0"}           // out of stock
    };

    public static void main(String[] args) throws IOException {
        Path out = Path.of(args.length > 0 ? args[0] : "testdata");
        LocalDate today = LocalDate.now();

        writePatients(out);
        writeAppointments(out, today);
        writeMedications(out);
        writePrescriptions(out, today);

        System.out.println("Test files written to: " + out.toAbsolutePath());
        System.out.println("Copy the Patients folder, medications.csv and prescriptions.csv into your program's folder.");
    }

    static String pid(int i) {
        return "P-" + i;
    }

    static void write(Path file, List<String> lines) throws IOException {
        Files.createDirectories(file.getParent());
        Files.write(file, lines);
    }

    // ---------- Patients/PatientsData.csv ----------
    // id,first,last,phone,address,day,month,year,age,emergencyName,emergencyPhone
    static void writePatients(Path out) throws IOException {
        List<String> lines = new ArrayList<>();
        int thisYear = LocalDate.now().getYear();
        for (int i = 0; i < PATIENTS.length; i++) {
            String[] p = PATIENTS[i];
            int age = thisYear - Integer.parseInt(p[6]);        // same rule as Patient.calcPatientAge()
            lines.add(String.join(",", pid(i), p[0], p[1], p[2], p[3], p[4], p[5], p[6],
                    String.valueOf(age), p[7], p[8]));
        }
        write(out.resolve("Patients").resolve("PatientsData.csv"), lines);
    }

    // ---------- Patients/P-n/appointments.csv ----------
    // appointmentId,patientId,doctorId,departmentId,STATUS,day,month,year,hour,minute
    static int appNo = 0;

    static String app(int patient, int doctor, String status, LocalDate d, int hour, int min) {
        appNo++;
        String id = "A-" + appNo + "-" + d.getDayOfMonth() + d.getMonthValue() + d.getYear();
        return String.join(",", id, pid(patient), DOCTORS[doctor], DEPARTMENTS[doctor], status,
                String.valueOf(d.getDayOfMonth()), String.valueOf(d.getMonthValue()),
                String.valueOf(d.getYear()), String.valueOf(hour), String.valueOf(min));
    }

    static void writeAppointments(Path out, LocalDate today) throws IOException {
        List<List<String>> perPatient = new ArrayList<>();
        for (int i = 0; i < PATIENTS.length; i++) {
            perPatient.add(new ArrayList<>());
        }
        LocalDate yesterday = today.minusDays(1);
        LocalDate tomorrow = today.plusDays(1);
        LocalDate nextWeek = today.plusDays(7);

        // TODAY, spread over 8:00 - 15:00, one status of each kind.
        // Expected dashboard: Appointments 7 (cancelled not counted), Patients Today 3
        // (checked in + in progress + completed), schedule rows 8.
        perPatient.get(0).add(app(0, 0, "COMPLETED", today, 8, 0));
        perPatient.get(1).add(app(1, 1, "IN_PROGRESS", today, 9, 30));
        perPatient.get(2).add(app(2, 2, "CHECKED_IN", today, 10, 0));
        perPatient.get(3).add(app(3, 0, "CANCELLED", today, 11, 30));
        perPatient.get(4).add(app(4, 1, "BOOKED", today, 12, 0));
        perPatient.get(5).add(app(5, 2, "BOOKED", today, 13, 30));
        perPatient.get(6).add(app(6, 0, "NO_SHOW", today, 14, 0));
        perPatient.get(7).add(app(7, 1, "BOOKED", today, 15, 0));

        // NOT today: must not appear on the dashboard schedule
        perPatient.get(8).add(app(8, 2, "COMPLETED", yesterday, 9, 0));
        perPatient.get(9).add(app(9, 0, "BOOKED", tomorrow, 10, 30));
        perPatient.get(10).add(app(10, 1, "BOOKED", nextWeek, 11, 0));

        // a patient with two appointments (tests several lines in one file)
        perPatient.get(0).add(app(0, 2, "BOOKED", nextWeek, 9, 0));

        // patient 11 has no appointments: no file at all (loader must cope)
        for (int i = 0; i < PATIENTS.length; i++) {
            if (!perPatient.get(i).isEmpty()) {
                write(out.resolve("Patients").resolve(pid(i)).resolve("appointments.csv"), perPatient.get(i));
            }
        }
    }

    // ---------- medications.csv ----------
    // id,name,category,stock,reorderLevel,unitPrice
    static void writeMedications(Path out) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String[] m : MEDS) {
            lines.add(String.join(",", m));
        }
        write(out.resolve("medications.csv"), lines);
    }

    // ---------- prescriptions.csv (one line per item) ----------
    // rxId,patientId,doctorId,date,status,rejectionReason,medId,medName,dosage,frequency,duration,instructions,prescribedQty,dispensedQty,unitPrice
    static String item(String rx, int patient, int doctor, LocalDate date, String status, String reason,
            int med, String dosage, String freq, String duration, String instr, int prescribed, int dispensed) {
        String[] m = MEDS[med];
        return String.join(",", rx, pid(patient), DOCTORS[doctor], date.toString(), status, reason,
                m[0], m[1], dosage, freq, duration, instr,
                String.valueOf(prescribed), String.valueOf(dispensed), m[5]);
    }

    static void writePrescriptions(Path out, LocalDate today) throws IOException {
        LocalDate yesterday = today.minusDays(1);
        List<String> l = new ArrayList<>();

        // today, fully dispensed: counts towards today's revenue (2 x 12 + 1 x 35 = 59)
        l.add(item("RX-0", 0, 0, today, "DISPENSED", "", 0, "500mg", "3/day", "4 days", "after food", 2, 2));
        l.add(item("RX-0", 0, 0, today, "DISPENSED", "", 1, "250mg", "2/day", "5 days", "with water", 1, 1));
        // today, fully dispensed (3 x 22 = 66)
        l.add(item("RX-1", 1, 1, today, "DISPENSED", "", 3, "20mg", "1/day", "7 days", "before breakfast", 3, 3));
        // today, partial: only the dispensed part counts (1 x 18 = 18)
        l.add(item("RX-2", 2, 2, today, "PARTIAL", "", 2, "400mg", "2/day", "5 days", "after food", 2, 1));
        // today, pending: nothing dispensed yet, revenue 0
        l.add(item("RX-3", 4, 1, today, "PENDING", "", 0, "500mg", "2/day", "3 days", "after food", 2, 0));
        // today, rejected (item out of stock)
        l.add(item("RX-4", 5, 2, today, "REJECTED", "Out of stock", 4, "10mg", "1/day", "10 days", "at night", 1, 0));
        // yesterday, dispensed: must NOT count towards today's revenue
        l.add(item("RX-5", 8, 2, yesterday, "DISPENSED", "", 0, "500mg", "3/day", "4 days", "after food", 4, 4));

        write(out.resolve("prescriptions.csv"), l);
        // expected revenue today = 59 + 66 + 18 = 143.00
    }
}