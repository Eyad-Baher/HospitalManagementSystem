/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package hospitalmanagement;

import Appointments.AppointmentFileManager;
import GUIScreens.MainFrame;
import Patient.PatientFileManager;

/**
 *
 * @author HP
 */
public class HospitalManagement {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
    // 1. departments and doctors first (teammate's loaders; add these when they exist)
    // 2. patients
    PatientFileManager.loadPatientDetails();
    // 3. appointments (needs patients, doctors and departments already loaded)
    AppointmentFileManager.loadAll();

    // save everything when the program closes
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
        PatientFileManager.saveAllPatients();
        AppointmentFileManager.saveAll();
    }));

    java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
}
    
}
