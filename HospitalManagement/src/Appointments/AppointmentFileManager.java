package Appointments;

import AppointmentState.State;
import static AppointmentState.State.stateFromName;
import Departments.Department;
import Departments.DepartmentManager;
import Doctors.Doctor;
import Doctors.DoctorManager;
import Patient.Patient;
import Patient.PatientManager;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class AppointmentFileManager {

    private static String toCSV(Appointment app) {
        return app.getAppointmentID() + ","
                + app.getPatientID() + ","
                + app.getAppointmentDoctor().getDoctorId() + ","
                + app.getAppointmentDepDoctor().getDepartmentId() + ","
                + app.getAppointmentStatus().name() + ","
                + app.getDay() + ","
                + app.getMonth() + ","
                + app.getYear() + ","
                + app.getHour() + ","
                + app.getMinute();
    }

    public static void saveToPateintFile(String patientID) {
        Patient p = PatientManager.searchById(patientID);
        if (p == null) {
            return;
        }

        Path patientAppDir = Paths.get("Patients", patientID, "appointments.csv");
        try {
            BufferedWriter fwriter = Files.newBufferedWriter(patientAppDir);

            for (Appointment app : p.getPatientAppointments()) {

                fwriter.write(toCSV(app));
                fwriter.newLine();

            }
            fwriter.close();

        } catch (IOException ex) {
            System.getLogger(AppointmentFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

    public static void loadPatientAppointments(String patientID) {
        Patient p = PatientManager.searchById(patientID);
        Path patientAppDir = Paths.get("Patients", patientID, "appointments.csv");

        if (p == null || !Files.exists(patientAppDir)) {
            return;
        }

        p.getPatientAppointments().clear();

        try {
            BufferedReader freader = Files.newBufferedReader(patientAppDir);
            String line;
            while ((line = freader.readLine()) != null) {
                try {
                    Appointment app = parseDetails(line);
                    p.getPatientAppointments().add(app);
                    Appointment.registerLoadedId(app.getAppointmentID());
                } catch (RuntimeException ex) {
                    System.getLogger(AppointmentFileManager.class.getName()).log(System.Logger.Level.WARNING, "Skipped bad line: " + line, ex);
                }
            }
            freader.close();

        } catch (IOException ex) {
            System.getLogger(AppointmentFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

    private static Appointment parseDetails(String details) {
        String[] splitDetails = details.split(",", -1);

        if (splitDetails.length != 10) {
            throw new IllegalArgumentException("Expected 10 fields");
        }

        String appointmentId = splitDetails[0].trim();
        String patientId = splitDetails[1].trim();
        String doctorId = splitDetails[2].trim();
        String departmentId = splitDetails[3].trim();
        String statusName = splitDetails[4].trim();
        int day = Integer.parseInt(splitDetails[5].trim());
        int month = Integer.parseInt(splitDetails[6].trim());
        int year = Integer.parseInt(splitDetails[7].trim());
        int hour = Integer.parseInt(splitDetails[8].trim());
        int minute = Integer.parseInt(splitDetails[9].trim());

        State status = stateFromName(statusName);
        Doctor doctor = DoctorManager.searchById(doctorId);
        Department department = DepartmentManager.searchById(departmentId);

        if (doctor == null || department == null) {
            throw new IllegalArgumentException("Unknown doctor or department");
        }

        return new Appointment(appointmentId, patientId, status, doctor, department,
                day, month, year, hour, minute);
    }

    public void saveAll() {
        try {
            BufferedWriter fwriter = new BufferedWriter(new FileWriter("AppointmentsAll.csv"));

            for (Appointment app : AppointmentManager.getAppointments()) {

                fwriter.write(toCSV(app));
                fwriter.newLine();

            }

            fwriter.close();
        } catch (IOException ex) {
            System.getLogger(AppointmentFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

    public static void loadAll() {
        AppointmentManager.getAppointments().clear();                                  
        for (Patient p : PatientManager.getPatients()) {

            AppointmentFileManager.loadPatientAppointments(p.getPatientId());   

            for (Appointment app : p.getPatientAppointments()) {
                AppointmentManager.addAppointment(app);                         
            }
        }
    }

}
