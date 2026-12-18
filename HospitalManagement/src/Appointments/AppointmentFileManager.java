/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 *
 * @author HP
 */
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



    public void saveToPateintFile(String patientID) {
        Patient p = PatientManager.searchById(patientID);

        Path patientAppDir = Paths.get("Patients\\" + patientID);
        try {
            BufferedWriter fwriter = Files.newBufferedWriter(patientAppDir, StandardOpenOption.APPEND);

            for (Appointment app : p.getPatientAppointments()) {

                fwriter.write(toCSV(app));
                fwriter.newLine();

            }

        } catch (IOException ex) {
            System.getLogger(AppointmentFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

    public void loadPatientAppointments(String patientID) {
        Patient p = PatientManager.searchById(patientID);
        Path patientAppDir = Paths.get("Patients\\" + patientID);
        
        try {
            BufferedReader freader = Files.newBufferedReader(patientAppDir);
            String line;
            while((line = freader.readLine())!=null)
            {
                Appointment app = parseDetails(line);
                p.getPatientAppointments().add(app);
            }
            
        } catch (IOException ex) {
            System.getLogger(AppointmentFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }
    
    private static Appointment parseDetails(String details) {
    String[] splitDetails = details.split(",", -1);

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

    return new Appointment(appointmentId, patientId, status, doctor, department,
            day, month, year, hour, minute);
}
}
