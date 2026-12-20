/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patient;

/**
 *
 * @author HP
 */
import Appointments.AppointmentFileManager;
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
                + patient.getPatientFirstName() + ","
                + patient.getPatientLastName() + ","
                + patient.getPatientPhone() + ","
                + patient.getPatientAddress() + ","
                + patient.getPatientDay() + ","
                + patient.getPatientMonth() + ","
                + patient.getPatientYear() + ","
                + patient.getPatientAge() + ","
                + patient.getPatientEmergencyContact().getContactname() + ","
                + patient.getPatientEmergencyContact().getContactNumber();
    }

    public static boolean saveAllPatients() {
        Path patientDataPath = Path.of("Patients", "PatientsData.csv");

        try {
            BufferedWriter fWriter = Files.newBufferedWriter(patientDataPath);

            for (Patient p : PatientManager.getPatients()) {
                fWriter.write(toCSV(p));
                fWriter.newLine();

            }
            fWriter.close();
            return true;

        } catch (IOException ex) {
            System.getLogger(PatientFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return false;
        }

    }

    public static void loadPatientDetails() {
        Path patientDataPath = Path.of("Patients", "PatientsData.csv");
        String[] idDetails = null;
        if (!Files.exists(patientDataPath)) {
            return;
        }

        try {
            BufferedReader fReader = Files.newBufferedReader(patientDataPath);
            String line;
            while ((line = fReader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;                      // skip empty lines
                }

                try {
                    Patient p = parseDetails(line);
                    PatientManager.getPatients().add(p);
                    AppointmentFileManager.loadPatientAppointments(p.getPatientId());
                    idDetails = p.getPatientId().split("-");
                } catch (RuntimeException ex) {
                    System.getLogger(PatientFileManager.class.getName())
                            .log(System.Logger.Level.WARNING, "Skipped bad patient line: " + line, ex);
                }
            }
            if (idDetails != null) {
                updatePatientCount(idDetails[1]);
            }

        } catch (IOException ex) {
            System.getLogger(PatientFileManager.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

    }

    private static Patient parseDetails(String details) {
        // -1 keeps trailing empty fields (e.g. a blank emergency number)
        String[] splitDetails = details.split(",", -1);

        String patientId = splitDetails[0].trim();
        String patientFirstName = splitDetails[1].trim();
        String patientLastName = splitDetails[2].trim();
        String patientPhone = splitDetails[3].trim();
        String patientAddress = splitDetails[4].trim();
        int patientDay = Integer.parseInt(splitDetails[5].trim());
        int patientMonth = Integer.parseInt(splitDetails[6].trim());
        int patientYear = Integer.parseInt(splitDetails[7].trim());
        int patientAge = Integer.parseInt(splitDetails[8].trim());

        String emergencyName = splitDetails[9].trim();
        String emergencyPhone = splitDetails[10].trim();

        EmergencyContact patientEmergencyContact = new EmergencyContactBuilder()
                .setContactName(emergencyName)
                .setContactNumber(emergencyPhone)
                .build();

        return new PatientBuilder()
                .setPatientId(patientId)
                .setPatientFirstName(patientFirstName)
                .setPatientLastName(patientLastName)
                .setPatientPhone(patientPhone)
                .setPatientAddress(patientAddress)
                .setPatientDay(patientDay)
                .setPatientMonth(patientMonth)
                .setPatientYear(patientYear)
                .setPatientAge(patientAge)
                .setPatientEmergencyContact(patientEmergencyContact)
                .buildoldPatient();
    }

    private static void updatePatientCount(String patientNum) {

        int patientCount = Integer.parseInt(patientNum);
        Patient.setPatientCount(++patientCount);

    }

}
