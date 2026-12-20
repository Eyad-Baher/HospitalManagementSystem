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
public class InProgressState extends State {

    @Override
    public String name() {
        return "IN_PROGRESS";
    }

    @Override
    public boolean complete(Appointment a) {
        a.setAppointmentStatus(StateManager.completed());
        return true;
    }

}
