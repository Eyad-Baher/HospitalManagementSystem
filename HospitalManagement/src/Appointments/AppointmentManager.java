/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Appointments;

import java.io.BufferedWriter;
import java.util.ArrayList;
import java.nio.*;

/**
 *
 * @author HP
 */
public class AppointmentManager {

    private static ArrayList<Appointment> appointments = new ArrayList<>();

    public static ArrayList<Appointment> getAppointments() {
        return appointments;
    }



    public static void addAppointment(Appointment app) {
        appointments.add(app);
    }

    public static Appointment searchByID(String appID) {
        for (Appointment appointment : appointments) {

            if (appointment.getAppointmentID().equals(appID)) {
                return appointment;
            }

        }
        return null;
    }

    public static int getNumAppointments() {
        return appointments.size();
    }

    
}
