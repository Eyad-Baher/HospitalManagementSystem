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
public class CheckedInState extends State {

    @Override
    public String name() {
        return "CHECKED_IN";
    }

    @Override
    public boolean start(Appointment a) {
        a.setAppointmentStatus(StateManager.inProgress());
        return true;
    }

    @Override
    public boolean cancel(Appointment a) {
        a.setAppointmentStatus(StateManager.cancelled());
        return true;
    }

    @Override
    public boolean markNoShow(Appointment a) {
        a.setAppointmentStatus(StateManager.noShow());
        return true;
    }

    @Override
    public boolean canReschedule() {
        return true;
    }

}
