/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctors;

import Departments.Department;

/**
 *
 * @author maria
 */
public class DoctorBuilder {
    private String Id;
    private String firstName;
    private String lastName;
    private String phoneNum;
    private Department department;
    private double consultationFee;
    private int appointmentDuration=30;
    private boolean active=true;
    private String specialty;
    private WorkingSchedule workingSchedule;
    
    
    public DoctorBuilder setId(String Id)
    {
        this.Id=Id;
        return this;
    }
    
    public DoctorBuilder setFirstName(String firstName)
    {
        this.firstName=firstName;
        return this;
    }
    
    public DoctorBuilder setLastName(String lastName)
    {
        this.lastName=lastName;
        return this;
    }
    
    public DoctorBuilder setPhoneNum(String phoneNum)
    {
        this.phoneNum=phoneNum;
        return this;
    }
    
    public DoctorBuilder setDepartment(Department department)
    {
        this.department=department;
        return this;
    }
    
    public DoctorBuilder setConsultationFee(double consultationFee)
    {
        this.consultationFee=consultationFee;
        return this;
    }
    
    public DoctorBuilder setAppointmentDuration(int appointmentDuration)
    {
        this.appointmentDuration=appointmentDuration;
        return this;
    }
    
    public DoctorBuilder setWorkingSchedule(WorkingSchedule workingSchedule)
    {
        this.workingSchedule=workingSchedule;
        return this;
    }
    
    public DoctorBuilder setActive(boolean active)
    {
        this.active=active;
        return this;
    }
    
    public DoctorBuilder setSpecialty(String specialty)
    {
        this.specialty=specialty;
        return this;
    }
    
    public Doctor build()
    {
        return new Doctor(firstName, lastName, phoneNum, department, consultationFee, appointmentDuration, workingSchedule, active, specialty);
    }
    
    
}
    /*public DoctorBuilder activate()
    {
        this.active=true;
        return this;
    }
    
    public DoctorBuilder deactivate()
    {
        this.active=false;
        return this;
    }*/