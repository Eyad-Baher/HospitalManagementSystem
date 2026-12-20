/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctors;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Set;

/**
 *
 * @author maria
 */
public class WorkingSchedule {
    private int[] workingDays;
    private LocalTime startOfShift;
    private LocalTime endOfShift;
    
    public WorkingSchedule(int[] workingDays, LocalTime startOfShift, LocalTime endOfShift)
    {
        /*this.workingDays= new boolean[8];
        for(int i=1;i<8;i++)
        {
            if(workingDays[i] == true)
                this.workingDays[i]=true;
            this.workingDays[i]=false;
        }*/
        this.workingDays=workingDays;
        this.startOfShift=startOfShift;
        this.endOfShift=endOfShift;
    }

    public int[] getWorkingDays() {
        return workingDays;
    }

    public LocalTime getStartOfShift() {
        return startOfShift;
    }

    public LocalTime getEndOfShift() {
        return endOfShift;
    }
    
    public boolean isOnWorkingDay(LocalDate date)
    {
        int day= date.getDayOfWeek().getValue();
        for (int w: workingDays)
        {
            if(w==day)
                return true;
        }
        return false;
        
    }
    
    public boolean isWithinWorkingHours(LocalDate date, LocalTime start, int duration)
    {
        if(!isOnWorkingDay(date) || duration<=0)
        {
            return false;
        }
        
        LocalTime end = start.plusMinutes(duration);
        if(start.compareTo(startOfShift)>=0 && end.compareTo(endOfShift)<=0)
        {
            return true;
        }
        return false;
    }
    
    public ArrayList<LocalTime> generateSlots(LocalDate date, int duration)
    {
        ArrayList<LocalTime> slots = new ArrayList<>();
        if(duration<=0 || !isOnWorkingDay(date))
        {
            return slots;
        }
        LocalTime start=startOfShift;
        LocalTime end=start.plusMinutes(duration);
        while(end.compareTo(endOfShift)<=0)
        {
            slots.add(start);
            start=end;
            end=start.plusMinutes(duration);
        }
        
        return slots;
    }
}
