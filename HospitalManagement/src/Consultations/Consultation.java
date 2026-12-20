/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Consultations;

import Doctors.Doctor;
import java.time.LocalDate;

/**
 *
 * @author maria
 */
public class Consultation {
    public static int consultationCount=0;
    private final String Id;
    private final String patientId;
    private final String appointmentId;
    private Doctor doctor;
    private String symptoms;
    private Vitals vitals;
    private String diagnosis;
    private Test testRequest;
    private String prescriptionId;
    private LocalDate completedOn;

    public Consultation(String Id, String patientId, String appointmentId, Doctor doctor, String symptoms, Vitals vitals, String diagnosis, Test testRequest, String prescriptionId, LocalDate completedOn) {
        this.Id = Id;
        if(getIntegerId(Id)>consultationCount)
        {
            consultationCount=getIntegerId(Id);
        }
        this.patientId = patientId;
        this.appointmentId = appointmentId;
        this.doctor = doctor;
        this.symptoms = symptoms;
        this.vitals = vitals;
        this.diagnosis = diagnosis;
        this.testRequest = testRequest;
        this.prescriptionId = prescriptionId;
        this.completedOn = completedOn;
    }

    public Consultation(String patientId, String appointmentId, Doctor doctor, String symptoms, Vitals vitals, String diagnosis, Test testRequest, String prescriptionId, LocalDate completedOn) {
        this.Id=generateId();
        consultationCount++;
        
        this.patientId = patientId;
        this.appointmentId = appointmentId;
        this.doctor = doctor;
        this.symptoms = symptoms;
        this.vitals = vitals;
        this.diagnosis = diagnosis;
        this.testRequest = testRequest;
        this.prescriptionId = prescriptionId;
        this.completedOn = completedOn;
        
    }

    public static int getConsultationCount() {
        return consultationCount;
    }

    public String getId() {
        return Id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public Vitals getVitals() {
        return vitals;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public Test getTestRequest() {
        return testRequest;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public LocalDate getCompletedOn() {
        return completedOn;
    }
    
    
    
    private static String generateId()
    {
        return "C-"+consultationCount;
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
    
    public boolean isCompleted()
    {
        if (completedOn!=null)
            return true;
        return false;
    }
    
    void markCompleted(LocalDate d)
    {
        this.completedOn=d;
    }
    
    
}
