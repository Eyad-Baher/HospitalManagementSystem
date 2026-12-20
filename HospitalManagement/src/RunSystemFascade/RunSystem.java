/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package RunSystemFascade;

import Appointments.*;
import LoginBackend.*;
import Patient.*;

/**
 *
 * @author HP
 */
public class RunSystem {

    private RunSystem() {
    }

    public static void start() {
        LoginFileManager.loadUsers();
        PatientFileManager.loadPatientDetails();
        AppointmentFileManager.loadAll();
        // TODO: PharmacyManager.load();
        // TODO: BillingManager.load();

        // registered LAST: if a load above crashes we never save half-loaded data
        Runtime.getRuntime().addShutdownHook(new Thread(RunSystem::shutdown));
    }

    public static String login(String username, String password) {
        if (!loginManger.login(username, password)) {
            return "Wrong user-name or password";
        }

        if (RoleFactory.currentRole() == null) {
            loginManger.logout();
            return "This Account has no valid role";
        }
        
        return null;

    }

    public static void logout() {
        loginManger.logout();
    }

    public static void shutdown() {
        PatientFileManager.saveAllPatients();
        AppointmentFileManager.saveAll();
        // TODO: PharmacyFileManager.saveAll();
        // TODO: BillingFileManager.saveAll();
    }
}
