/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patient;

/**
 *
 * @author HP
 */
import Appointments.Appointment;
import Contacts.*;
import TimeManager.AllTimeManager;
import java.util.ArrayList;

public class Patient {

    private static int patientCount = 0;

    private String patientId;
    private String patientFirstName;
    private String patientLastName;

    private String patientPhone;
    private String patientAddress;
    private int patientDay;
    private int patientMonth;
    private int patientYear;
    private int patientAge;
    private EmergencyContact patientEmergencyContact;
    
    private ArrayList<Appointment> patientAppointments = new ArrayList<>();

    public ArrayList<Appointment> getPatientAppointments() {
        return patientAppointments;
    }

    public void setPatientAppointments(ArrayList<Appointment> patientAppointments) {
        this.patientAppointments = patientAppointments;
    }
    

    public Patient(String patientFirstName,String patientLastName, String patientPhone, String patientAddress, int patientDay, int patientMonth, int patientYear, EmergencyContact patientEmergencyContact) {

        patientId = generatePatientID();
        patientCount++;

        this.patientFirstName = patientFirstName;
        this.patientLastName = patientLastName;
        this.patientPhone = patientPhone;
        this.patientAddress = patientAddress;
        this.patientDay = patientDay;
        this.patientMonth = patientMonth;
        this.patientYear = patientYear;

        patientAge = calcPatientAge();

        this.patientEmergencyContact = patientEmergencyContact;

        PatientFileManager.createDir(patientId);
    }

    public Patient(String patientID, String patientFirstName,String patientLastName, String patientPhone, String patientAddress, int patientDay, int patientMonth, int patientYear, EmergencyContact patientEmergencyContact) {

        patientId = patientID;
        patientCount++;

        this.patientFirstName = patientFirstName;
        this.patientLastName = patientLastName;
        this.patientPhone = patientPhone;
        this.patientAddress = patientAddress;
        this.patientDay = patientDay;
        this.patientMonth = patientMonth;
        this.patientYear = patientYear;

        patientAge = calcPatientAge();

        this.patientEmergencyContact = patientEmergencyContact;

        PatientFileManager.createDir(patientId);
    }

    public static int getPatientCount() {
        return patientCount;
    }

    public static void setPatientCount(int patientCount) {
        Patient.patientCount = patientCount;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getPatientFirstName() {
        return patientFirstName;
    }

    public void setPatientFirstName(String patientFirstName) {
        this.patientFirstName = patientFirstName;
    }

    public String getPatientLastName() {
        return patientLastName;
    }

    public void setPatientLastName(String patientLastName) {
        this.patientLastName = patientLastName;
    }


    public String getPatientPhone() {
        return patientPhone;
    }

    public void setPatientPhone(String patientPhone) {
        this.patientPhone = patientPhone;
    }

    public String getPatientAddress() {
        return patientAddress;
    }

    public void setPatientAddress(String patientAddress) {
        this.patientAddress = patientAddress;
    }

    public int getPatientDay() {
        return patientDay;
    }

    public void setPatientDay(int patientDay) {
        this.patientDay = patientDay;
    }

    public int getPatientMonth() {
        return patientMonth;
    }

    public void setPatientMonth(int patientMonth) {
        this.patientMonth = patientMonth;
    }

    public int getPatientYear() {
        return patientYear;
    }

    public void setPatientYear(int patientYear) {
        this.patientYear = patientYear;
    }

    public int getPatientAge() {
        return patientAge;
    }

    public void setPatientAge(int patientAge) {
        this.patientAge = patientAge;
    }

    public EmergencyContact getPatientEmergencyContact() {
        return patientEmergencyContact;
    }

    public void setPatientEmergencyContact(EmergencyContact patientEmergencyContact) {
        this.patientEmergencyContact = patientEmergencyContact;
    }

    private int calcPatientAge() {
        return AllTimeManager.getYear() - patientYear;
    }

    public static String generatePatientID() {
        return "P-" + patientCount;
    }

}
