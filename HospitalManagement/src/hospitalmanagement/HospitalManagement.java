/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package hospitalmanagement;

import GUIScreens.LoginScreen;
import RunSystemFascade.RunSystem;

/**
 *
 * @author HP
 */
public class HospitalManagement {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        RunSystem.start();
        java.awt.EventQueue.invokeLater(() -> new LoginScreen().setVisible(true));
    }

}
