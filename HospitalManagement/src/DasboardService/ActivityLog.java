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
    
    public void start() {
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
        for (int i = recentEvents.size(); i > n; i--) {
            
            recentActivity.add(recentEvents.get(i));
        }
        
        return recentActivity;
    }
    
}
