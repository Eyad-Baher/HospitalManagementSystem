/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Doctors;

import Departments.Department;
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
    
    public static ArrayList<Doctor> getByDepartment(Department dept) 
    {
        ArrayList<Doctor> doctors = new ArrayList<>();
        if (dept == null) {
            return doctors;
        }
        for (Doctor d : doctorList) {
            if (d.isActive() && d.getDepartment() != null && d.getDepartment().getId().equals(dept.getId())) {
                doctors.add(d);
            }
        }
        return doctors;
    }
    
    public static boolean isDepartmentInUse(Department dept) {
        for (Doctor d : doctorList) 
        {
            if (d.getDepartment() != null && d.getDepartment().getId().equals(dept.getId())) {
                return true;
            }
        }
        return false;
    }
    
    public static Doctor getDoctorAtIdx(int idx)
    {
        return doctorList.get(idx);
    }
    
    public static int findById(String DrId) {
        for (int i = 0; i < doctorList.size(); i++) {
            if (doctorList.get(i).getId().equals(DrId)) {
                return i;
            }
        }
        return -1;
    }
}
