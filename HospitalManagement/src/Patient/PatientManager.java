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

    public static void setPatients(ArrayList<Patient> patients) {
        PatientManager.patients = patients;
    }
    
    public static void addPatient(Patient p)
    {
        patients.add(p);
    }
    
    
}
