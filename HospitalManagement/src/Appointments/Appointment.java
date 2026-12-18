/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Appointments;

import AppointmentState.State;
import Departments.Department;
import Doctors.Doctor;

/**
 *
 * @author HP
 */
public class Appointment {
    
    private State appointmentStatus;
    private Doctor appointmentDoctor;
    private Department appointmentDepDoctor;
    private int day;
    private int month;
    private int year;
    private int hour;
    private int minute;
    
    

    public Appointment(State appointmentStatus, Doctor appointmentDoctor, Department appointmentDepDoctor, int day, int month, int year, int hour, int minute) {
        this.appointmentStatus = appointmentStatus;
        this.appointmentDoctor = appointmentDoctor;
        this.appointmentDepDoctor = appointmentDepDoctor;
        this.day = day;
        this.month = month;
        this.year = year;
        this.hour = hour;
        this.minute = minute;
    }
    
    
    public boolean reschedule(int newDay, int newMonth, int newYear, int newHour, int newMin)
    {
        this.day = newDay;
        this.month = newMonth;
        this.year = newYear;
        this.hour = newHour;
        this.minute = newMin;
        
        return true;
    }

    public Doctor getAppointmentDoctor() {
        return appointmentDoctor;
    }

    public void setAppointmentDoctor(Doctor appointmentDoctor) {
        this.appointmentDoctor = appointmentDoctor;
    }

    public Department getAppointmentDepDoctor() {
        return appointmentDepDoctor;
    }

    public void setAppointmentDepDoctor(Department appointmentDepDoctor) {
        this.appointmentDepDoctor = appointmentDepDoctor;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }
    
    
    
    

    public State getAppointmentStatus() {
        return appointmentStatus;
    }

    public void setAppointmentStatus(State appointmentStatus) {
        this.appointmentStatus = appointmentStatus;
    }
    
    
    
}
