package Doctors;

import Departments.Department;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 *
 * @author HP
 */
public class Doctor {
    //private final String doctorId;
    //private final String departmentName;

    private final String Id;
    private String firstName;
    private String lastName;
    private String phoneNum;
    private Department department;
    private double consultationFee;
    private int appointmentDuration=30;
    private WorkingSchedule workingSchedule;
    private boolean active;
    private String specialty;
    private static int doctorCount=0;
    
    ///
    private String departmentName;

    public Doctor(String Id, String firstName, String lastName, String phoneNum, Department department, double consultationFee, int appointmentDuration, WorkingSchedule workingSchedule, boolean active, String specialty) {
        this.Id = Id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNum = phoneNum;
        this.department = department;
        this.consultationFee = consultationFee;
        this.appointmentDuration = appointmentDuration;
        this.workingSchedule=workingSchedule;
        this.active = active;
        this.specialty=specialty;
    }
    
    public Doctor(String firstName, String lastName, String phoneNum, Department department, double consultationFee, int appointmentDuration, WorkingSchedule workingSchedule, boolean active, String specialty) {
        this.Id = generateDoctorId();
        doctorCount++;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNum = phoneNum;
        this.department = department;
        this.consultationFee = consultationFee;
        this.appointmentDuration = appointmentDuration;
        this.workingSchedule=workingSchedule;
        this.active = active;
        this.specialty=specialty;
    }
    
    //for testers
    public Doctor(String Id, String departmentName)
    {
        this.Id=Id;
        this.departmentName=departmentName;
    }
    
    public static String generateDoctorId()
    {
        String Id="Dr-"+doctorCount;
        return Id;
    }
    
    public String getDoctorId() {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        return Id;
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

    public int getAppointmentDuration() {
        return appointmentDuration;
    }

    public WorkingSchedule getWorkingSchedule() {
        return workingSchedule;
    }

    public boolean isActive() {
        return active;
    }

    public String getSpecialty() {
        return specialty;
    }
    
    public void deactivate()
    {
        this.active=false;
    }
    
    //eyad wanted it
    public String getDoctorsDepId()
    {
        return this.getDepartment().getId();
    }
    
    public static int getIntegerId(String Id)
    {
        if(Id==null)
        {
            return -1;
        }
        String[] splitId=Id.trim().split("-");
        int integerId =Integer.parseInt(splitId[1]);
        return integerId;
    }

    public boolean isAvailableToWork(LocalDate date, LocalTime start)
    {
        if(!workingSchedule.isWithinWorkingHours(date, start,appointmentDuration))
        {
            return false;
        }
        return true;
    }

    public static void setDoctorCount(int doctorCount) {
        Doctor.doctorCount = doctorCount;
    }
    
    
}
