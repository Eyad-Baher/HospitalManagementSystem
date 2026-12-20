/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DasboardService;

import TimeManager.AllTimeManager;
import java.util.ArrayList;

/**
 *
 * @author HP
 */
public class ActivityLog implements DataChangeListener {

    private ArrayList<String> recentEvents = new ArrayList<>();
    private boolean started = false;

    public void start() {
        if (started) {
            return;
        }
        started = true;
        HospitalEvents.subscribe(this);
    }

    @Override
    public void onChange(Events ev) {
        if (ev.hasLevel(Events.LEVEL_ACTIVITY)) {
            recentEvents.add(AllTimeManager.getToday() + ": " + ev.getMessage());
        }
    }

    public ArrayList<String> getrecent(int n) {
        ArrayList<String> recentActivity = new ArrayList<>();
        for (int i = recentEvents.size() - 1; i >= 0 && recentActivity.size() < n; i--) {
            recentActivity.add(recentEvents.get(i));
        }

        return recentActivity;
    }

}
