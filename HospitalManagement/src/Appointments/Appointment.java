/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Appointments;

import AppointmentState.State;

/**
 *
 * @author HP
 */
public class Appointment {
    
    private State appointmentStatus;

    public State getAppointmentStatus() {
        return appointmentStatus;
    }

    public void setAppointmentStatus(State appointmentStatus) {
        this.appointmentStatus = appointmentStatus;
    }
    
    
    
}
