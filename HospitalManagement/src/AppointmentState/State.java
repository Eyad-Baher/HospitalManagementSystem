/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package AppointmentState;

import Appointments.Appointment;

/**
 *
 * @author HP
 */
public abstract class State {

    public abstract String name();

    public boolean checkIn(Appointment a) {
        return false;
    }

    public boolean start(Appointment a) {
        return false;
    }

    public boolean complete(Appointment a) {
        return false;
    }

    public boolean cancel(Appointment a) {
        return false;
    }

    public boolean markNoShow(Appointment a) {
        return false;
    }

}
