/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package AppointmentState;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author HP
 */
public class StateManager {

    private static final Map<String, State> pool = new HashMap<>();

    public static State get(String name) {
        State s = pool.get(name);
        if (s == null) {
            s = create(name);
            pool.put(name, s);
        }
        return s;
    }

    private static State create(String name) {
        switch (name) {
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
                throw new IllegalArgumentException("Unknown appointment status: " + name);
        }
    }

    public static State booked() {
        return get("BOOKED");
    }

    public static State checkedIn() {
        return get("CHECKED_IN");
    }

    public static State inProgress() {
        return get("IN_PROGRESS");
    }

    public static State completed() {
        return get("COMPLETED");
    }

    public static State cancelled() {
        return get("CANCELLED");
    }

    public static State noShow() {
        return get("NO_SHOW");
    }
}
