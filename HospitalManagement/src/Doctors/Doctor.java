/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctors;

import Departments.Department;

/**
 *
 * @author HP
 */
public class Doctor {

    private /*final*/ String Id;
    private String firstName;
    private String lastName;
    private String phoneNum;
    private Department department;
    private double consultationFee;
    private double appointmentDuration;
    private boolean active;
    
    
    
    public String getDoctorId() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public String getId() {
        return Id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNum() {
        return phoneNum;
    }

    public Department getDepartment() {
        return department;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public double getAppointmentDuration() {
        return appointmentDuration;
    }

    public boolean isActive() {
        return active;
    }

    
        
}
