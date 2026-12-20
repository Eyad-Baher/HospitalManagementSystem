/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Consultations;

import Doctors.Doctor;
import Doctors.DoctorManager;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import javax.swing.JOptionPane;

/**
 *
 * @author maria
 */
public class ConsultationFileManager {
    public static final String CFILENAME = "consultations.csv";
    
    public static String toCSV(Consultation c)
    {
        if(c==null)
        {
            return null;
        }
        return c.getId()+ ","
                + c.getPatientId() +","
                + c.getAppointmentId()+","
                + c.getDoctor().getDoctorId() +","
                + c.getSymptoms()+","
                + c.getVitals().getSystolic()+","
                + c.getVitals().getDiastolic()+","
                + c.getVitals().getHeartRate()+","
                + c.getVitals().getTemperature()+","
                + c.getVitals().getOxygen()+","
                + c.getDiagnosis()+","
                + c.getTestRequest().getTestName()+","
                + c.getTestRequest().getTestNotes()+","
                + c.getPrescriptionId()+","
                + c.getCompletedOn().toString();
    }
    
    public static boolean saveToFile()
    {
        try{
            BufferedWriter fwriter = new BufferedWriter(new FileWriter(CFILENAME));
            for (Consultation c: ConsultationManager.getConsultationList())
            {
                String details=toCSV(c);
                fwriter.write(details);
                fwriter.newLine();
            } fwriter.close();
            
        } catch(IOException ex){
            JOptionPane.showMessageDialog(null,"Error occured while loading","error",JOptionPane.ERROR_MESSAGE);
            return false;
        }
         return true;   
    }
    
    public static void loadAll()
    {
        try {
            BufferedReader freader = new BufferedReader(new FileReader(CFILENAME));
            String line;
            while((line = freader.readLine())!=null)
            {
                Consultation c = parseDetails(line);
                ConsultationManager.addConsultation(c);
            }
            
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(null,"Error occured while loading","error",JOptionPane.ERROR_MESSAGE);
        }
        
    }
    
    public static Consultation parseDetails(String details)
    {
        String[] splitDetails= details.split(",");
        
        String Id=splitDetails[0].trim();
        String patientId= splitDetails[1].trim();
        String appointmentId=splitDetails[2].trim();
        
        String doctorId=splitDetails[3].trim();
        Doctor doctor=DoctorManager.searchById(doctorId);
        
        String symptoms=splitDetails[3];
        
        int systolic =Integer.parseInt( splitDetails[4].trim());
        int diastolic = Integer.parseInt(splitDetails[5].trim());
        int heartRate = Integer.parseInt(splitDetails[6].trim());
        double temperature = Double.parseDouble(splitDetails[7].trim());
        int oxygen = Integer.parseInt(splitDetails[8].trim());
        Vitals v = new Vitals(systolic, diastolic, heartRate, temperature, oxygen);
        
        String diagnosis= splitDetails[9].trim();
        
        String testName= splitDetails[10].trim();
        String testNotes = splitDetails[11].trim();
        Test testRequest= new Test(testName, testNotes);
        
        String prescriptionId = splitDetails[12].trim();
        LocalDate completedOn=LocalDate.parse(splitDetails[13].trim());
        
        Consultation c= new ConsultationBuilder()
                .setId(Id)
                .setPatientId(patientId)
                .setAppointmentId(appointmentId)
                .setDoctor(doctor)
                .setSymptoms(symptoms)
                .setVitals(v)
                .setDiagnosis(diagnosis)
                .setTestRequest(testRequest)
                .setPrescriptionId(prescriptionId)
                .setDateCompleted(completedOn)
                .buildForFile();  
            return c;
    }

    
}
