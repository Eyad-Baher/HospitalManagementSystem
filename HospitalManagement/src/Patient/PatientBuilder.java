/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Patient;

import Contacts.*;
import DasboardService.Events;
import DasboardService.HospitalEvents;

/**
 *
 * @author HP
 */
public class PatientBuilder {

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

    public PatientBuilder setPatientId(String patientId) {
        this.patientId = patientId;
        return this;
    }

    public PatientBuilder setPatientFirstName(String patientFirstName) {
        this.patientFirstName = patientFirstName;
        return this;
    }

    public PatientBuilder setPatientLastName(String patientLastName) {
        this.patientLastName = patientLastName;
        return this;
    }

    public PatientBuilder setPatientPhone(String patientPhone) {
        this.patientPhone = patientPhone;
        return this;
    }

    public PatientBuilder setPatientAddress(String patientAddress) {
        this.patientAddress = patientAddress;
        return this;
    }

    public PatientBuilder setPatientDay(int patientDay) {
        this.patientDay = patientDay;
        return this;
    }

    public PatientBuilder setPatientMonth(int patientMonth) {
        this.patientMonth = patientMonth;
        return this;
    }

    public PatientBuilder setPatientYear(int patientYear) {
        this.patientYear = patientYear;
        return this;
    }

    public PatientBuilder setPatientAge(int patientAge) {
        this.patientAge = patientAge;
        return this;
    }

    public PatientBuilder setPatientEmergencyContact(EmergencyContact patientEmergencyContact) {
        this.patientEmergencyContact = patientEmergencyContact;
        return this;
    }

    public Patient buildoldPatient() {
        return new Patient(patientId, patientFirstName, patientLastName, patientPhone, patientAddress, patientDay, patientMonth, patientYear, patientEmergencyContact);
    }

    public Patient buildnewPatient() {

        Patient p = new Patient(patientFirstName, patientLastName, patientPhone, patientAddress, patientDay, patientMonth, patientYear, patientEmergencyContact);

        HospitalEvents.publish(new Events("New patient registered: " + p.getPatientId(),
                Events.LEVEL_ACTIVITY, Events.LEVEL_COUNTERS));
        return p;
    }

}
