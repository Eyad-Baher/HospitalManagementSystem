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

    public static State stateFromName(String statusName) {
        switch (statusName) {
            case "BOOKED":
                return new BookedState();
            case "CHECKED_IN":
                return new CheckedInState();
            case "IN_PROGRESS":
                return new InProgressState();
            case "COMPLETED":
                return new CompletedState();
            case "CANCELLED":
                return new CancelledState();
            case "NO_SHOW":
                return new NoShowState();
            default:
                throw new IllegalArgumentException("Unknown appointment status: " + statusName);
        }
    }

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

    public boolean canReschedule() {
        return false;
    }

}
