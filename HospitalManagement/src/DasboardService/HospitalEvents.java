/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DasboardService;

import java.util.ArrayList;

/**
 *
 * @author HP
 */
public class HospitalEvents {

    private static ArrayList<DataChangeListener> listeners = new ArrayList<>();

    public static void subscribe(DataChangeListener l) {
        listeners.add(l);
    }

    public static void unsubscribe(DataChangeListener l) {
        try {
            listeners.remove(l);
        } catch (Exception e) {

        }
        return;
    }

    public static void publish(Events ev) {
        // loop over a copy of the list
        // try/catch around each call so a broken screen can't fail the booking

        ArrayList<DataChangeListener> listenerCopy = new ArrayList<>(listeners);

        for (DataChangeListener dataChangeListener : listenerCopy) {
            try {
                dataChangeListener.onChange(ev);

            } catch (Exception e) {
                continue;
            }
        }

    }

}
