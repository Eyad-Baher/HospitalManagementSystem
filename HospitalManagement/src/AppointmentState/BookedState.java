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
public class BookedState extends State {

    @Override
    public String name() {

        return "BOOKED";
    }

    @Override
    public boolean checkIn(Appointment a) {
        a.setAppointmentStatus(StateManager.checkedIn());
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
