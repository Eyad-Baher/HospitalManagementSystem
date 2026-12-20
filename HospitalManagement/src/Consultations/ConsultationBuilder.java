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
public class ConsultationBuilder {
    public static int consultationCount=0;
    private String Id;
    private String patientId;
    private String appointmentId;
    private Doctor doctor;
    private String symptoms;
    private Vitals vitals;
    private String diagnosis;
    private Test testRequest;
    private String prescriptionId;
    private LocalDate completedOn;
    
    public ConsultationBuilder setId(String Id)
    {
        this.Id=Id;
        return this;
    }
    
    public ConsultationBuilder setPatientId(String patientId)
    {
        this.patientId=patientId;
        return this;
    }
    
    public ConsultationBuilder setAppointmentId(String appointmentId)
    {
        this.appointmentId=appointmentId;
        return this;
    }
    
    public ConsultationBuilder setDoctor(Doctor doctor)
    {
        this.doctor=doctor;
        return this;
    }
    
    public ConsultationBuilder setSymptoms(String symptoms)
    {
        this.symptoms=symptoms;
        return this;
    }
    
    public ConsultationBuilder setVitals(Vitals vitals)
    {
        this.vitals=vitals;
        return this;
    }
    
    public ConsultationBuilder setDiagnosis(String diagnosis)
    {
        this.symptoms=symptoms;
        return this;
    }
    
    public ConsultationBuilder setTestRequest(Test testRequest)
    {
        this.testRequest=testRequest;
        return this;
    }
    
    public ConsultationBuilder setPrescriptionId(String prescriptionId)
    {
        this.prescriptionId=prescriptionId;
        return this;
    }
    
    public ConsultationBuilder setDateCompleted(LocalDate completedOn)
    {
        this.completedOn=completedOn;
        return this;
    }
    
    public Consultation build()
    {
        return new Consultation( patientId, appointmentId,  doctor, symptoms, vitals, diagnosis, testRequest, prescriptionId, completedOn);
    }
    
    public Consultation buildForFile()
    {
        return new Consultation(Id, patientId, appointmentId,  doctor, symptoms, vitals, diagnosis, testRequest, prescriptionId, completedOn);
    }
}
