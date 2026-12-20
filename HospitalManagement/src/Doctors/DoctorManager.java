/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctors;

import java.util.ArrayList;

/**
 *
 * @author HP
 */
public class DoctorManager {

    private static ArrayList<Doctor> doctorList= new ArrayList<>();
    
    public static Doctor searchById(String doctorId) {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        for (Doctor d: DoctorManager.doctorList)
        {
            if(d.getId().equals(doctorId))
                return d;
        }
        return null;
    }
    
    public static Doctor searchActiveDrById(String Id)
    {
        if(searchById(Id)==null)
        {
            //no doctor found
            return null;
        }
        for(Doctor d: DoctorManager.doctorList)
        {
            if(d.isActive())
                return d;
        }
        
        //no active doctors
        return null;
    }
    
    public static ArrayList<Doctor> getDoctorList() {
        return doctorList;
    }
    
    
    
}
