/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctors;

import Departments.Department;
import Departments.DepartmentManager;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import javax.swing.JOptionPane;

/**
 *
 * @author maria
 */
public class DoctorFileManager {
    public static final String DRFILENAME = "DoctorDetails.csv";
    
    public static String toCSV(Doctor d) {
        if (d == null || d.getDepartment() == null || d.getWorkingSchedule() == null) {
            return null;
        }
        WorkingSchedule s = d.getWorkingSchedule();
        StringBuilder days = new StringBuilder();
        for (int day : s.getWorkingDays()) {
            if (days.length() > 0) {
                days.append('|');
            }
            days.append(day);
        }
        return d.getId() + ","
                + d.getFirstName() + ","
                + d.getLastName() + ","
                + d.getPhoneNum() + ","
                + d.getDepartment().getId() + ","
                + d.getConsultationFee() + ","
                + d.getAppointmentDuration() + ","
                + days + ","
                + s.getStartOfShift() + ","
                + s.getEndOfShift() + ","
                + d.isActive();
    }
    
    public static boolean saveToFile()
    {
        try{
            BufferedWriter fwriter = new BufferedWriter(new FileWriter(DRFILENAME));
            for (Doctor d: DoctorManager.getDoctorList())
            {
                String details=toCSV(d);
                fwriter.write(details);
                fwriter.newLine();
            } fwriter.close();
            
        } catch(IOException ex){
            JOptionPane.showMessageDialog(null,"Error occured while loading","error",JOptionPane.ERROR_MESSAGE);
            return false;
        }
         return true;   
    }
    
    public static Doctor parseDetails(String details)
    {
        String[] splitDetails= details.split(",");
        String Id = splitDetails[0].trim();
        String firstName = splitDetails[1].trim();
        String lastName = splitDetails[2].trim();
        String phone = splitDetails[3].trim();
        
        String depId=splitDetails[4].trim();
        Department department= DepartmentManager.searchById(depId);
        
        double consultationFee= Double.parseDouble(splitDetails[5].trim());
        int appointmentDuration = Integer.parseInt(splitDetails[6].trim());
        
        String days=splitDetails[7].trim();
        int[] workingDays=parseDays(days);
        
        LocalTime start=LocalTime.parse(splitDetails[8].trim());
        LocalTime end = LocalTime.parse(splitDetails[9].trim());
        
        String active=splitDetails[10].trim();
        String specialty=splitDetails[11].trim();
        //workingSchedule= new WorkingSchedule(workingDays, start, end);
        
        return new DoctorBuilder()
                .setId(Id)
                .setFirstName(firstName)
                .setLastName(lastName)
                .setPhoneNum(phone)
                .setDepartment(department)
                .setConsultationFee(consultationFee)
                .setAppointmentDuration(appointmentDuration)
                .setWorkingSchedule(new WorkingSchedule(workingDays, start, end))
                .setActive(active.equals("true"))
                .setSpecialty(specialty)
                .build();
                
        
    }
    
    
    private static int[] parseDays(String text) {
        if (text.isEmpty()) {
            return null;
        }
        String[] parts = text.split("|");
        boolean[] found = new boolean[8];
        int[] days = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if (Integer.parseInt(p)<1 || Integer.parseInt(p)>7) {
                return null;
            }
            int day = Integer.parseInt(p);
            if (found[day]) {
                return null;
            }
            found[day] = true;
            days[i] = day;
        }
        return days;
    }
    
    public static void loadAll()
    {
        DoctorManager.getDoctorList().clear();
        int maxId = 0;
        try (BufferedReader freader = new BufferedReader(new FileReader(DRFILENAME))) {
            String line;
            while((line = freader.readLine())!=null)
            {
                if (line.isBlank()) {
                    continue;
                }
                Doctor d = parseDetails(line);
                DoctorManager.getDoctorList().add(d);
                maxId = Math.max(maxId, Doctor.getIntegerId(d.getId()));
            }
        } catch (FileNotFoundException ex) {
            return;                                     // first run: no file yet, not an error
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(null,"Error occured while loading","error",JOptionPane.ERROR_MESSAGE);
        }
        Doctor.setDoctorCount(maxId);                   // the next new doctor continues after the highest ID
    
    }
}
