/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patient;

import java.util.ArrayList;

/**
 *
 * @author HP
 */
public class PatientManager {

    private static ArrayList<Patient> patients = new ArrayList<>();

    public static ArrayList<Patient> getPatients() {
        return patients;
    }

    public static int getNumPatients() {
        return patients.size();
    }

    public static void setPatients(ArrayList<Patient> patients) {
        PatientManager.patients = patients;
    }

    public static int getPatientIndex(Patient patient) {
        for (int i = 0; i < patients.size(); i++) {

            if (patients.get(i).getPatientId().equals(patient.getPatientId())) {
                return i;
            }

        }
        return -1;
    }

    public static Patient searchById(String patID) {
        for (int i = 0; i < patients.size(); i++) {

            if (patients.get(i).getPatientId().equals(patID)) {
                return patients.get(i);
            }

        }
        return null;
    }

    public static boolean deletePatient(Patient patientToDel) {
        if (patientToDel == null) {
            return false;
        }

        int idToDel = getPatientIndex(patientToDel);
        if (idToDel != -1) {
            patients.remove(idToDel);
            PatientFileManager.saveAllPatients();
            return true;
        }
        return false;
    }

    public static boolean deletePatientByID(String ID) {
        return deletePatient(searchById(ID));
    }

    public static void addPatient(Patient p) {
        patients.add(p);
        PatientFileManager.saveAllPatients();
    }

}
