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
public class NoShowState extends State {

    @Override
    public String name() {
        return "NO_SHOW";
    }

    @Override
    public boolean checkIn(Appointment a) {
        a.setAppointmentStatus(StateManager.checkedIn());
        return true;
    }
}
