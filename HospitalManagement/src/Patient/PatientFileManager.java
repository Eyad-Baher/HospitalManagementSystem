/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patient;

/**
 *
 * @author HP
 */
import Contacts.*;
import java.io.*;
import java.nio.file.*;

public class PatientFileManager {

    public static void createDir(String patientID) {

        Path patientDir = Paths.get("Patients\\" + patientID);

        try {
            Files.createDirectories(patientDir);
        } catch (IOException ex) {
            System.getLogger(PatientFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

    private static String toCSV(Patient patient) {
        return patient.getPatientId() + ","
                + patient.getPatientName() + ","
                + patient.getPatientPhone() + ","
                + patient.getPatientAddress() + ","
                + patient.getPatientDay() + ","
                + patient.getPatientMonth() + ","
                + patient.getPatientYear() + ","
                + patient.getPatientAge() + ","
                + patient.getPatientEmergencyContact().getContactname()+ ","
                + patient.getPatientEmergencyContact().getContactNumber();
    }

    public static void loadPatientDetails() {
        Path patientDataPath = Path.of("Patients", "PatientsData.csv");
        try {
            BufferedReader fReader = Files.newBufferedReader(patientDataPath);
            String line;
            while ((line = fReader.readLine()) != null) {

                Patient p = parseDetails(line);
                PatientManager.addPatient(p);

            }
        } catch (IOException ex) {
            System.getLogger(PatientFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

    private static Patient parseDetails(String details) {
        String[] splitDetails = details.split(",");

        String patientId = splitDetails[0].trim();
        String patientName = splitDetails[1].trim();
        String patientPhone = splitDetails[2].trim();
        String patientAddress = splitDetails[3].trim();
        int patientDay = Integer.parseInt(splitDetails[4].trim());
        int patientMonth = Integer.parseInt(splitDetails[5].trim());
        int patientYear = Integer.parseInt(splitDetails[6].trim());
        int patientAge = Integer.parseInt(splitDetails[7].trim());

        String emergencyName = splitDetails[8].trim();
        String emergencyPhone = splitDetails[9].trim();

        EmergencyContact patientEmergencyContact = new EmergencyContactBuilder().
                setContactName(emergencyName).
                setContactNumber(emergencyPhone).
                build();

        Patient p = new PatientBuilder()
                .setPatientId(patientId)
                .setPatientName(patientName)
                .setPatientPhone(patientPhone)
                .setPatientAddress(patientAddress)
                .setPatientDay(patientDay)
                .setPatientMonth(patientMonth)
                .setPatientYear(patientYear)
                .setPatientAge(patientAge)
                .setPatientEmergencyContact(patientEmergencyContact)
                .build();

        return p;

    }

}
