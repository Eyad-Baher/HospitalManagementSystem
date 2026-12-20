/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctors;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

/**
 *
 * @author maria
 */
public class WorkingSchedule {
    private final int[] workingDays;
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
        if(start.compareTo(end)>=0)
        {
            return false;
        }
        return true;
    }
    
}
