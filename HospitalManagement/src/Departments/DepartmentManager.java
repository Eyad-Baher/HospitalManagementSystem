/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Departments;

import Doctors.Doctor;
import Doctors.DoctorManager;
import java.util.ArrayList;

/**
 *
 * @author HP
 */
public class DepartmentManager {

    private static ArrayList<Department> depList = new ArrayList<>();
    
    public static Department searchById(String departmentId) {
        //throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        
        for (Department d: DepartmentManager.depList)
        {
            if(d.getId().equals(departmentId))
                return d;
        }
        return null;
    }
    
    public static ArrayList<Department> getDepList()
    {
        return DepartmentManager.depList;
    }
    
    public void deleteDepartment(String Id)
    {
        boolean found = false;
        Department toBeDeleted=null;
        for(Department d: depList)
        {
            if(d.getId().equals(Id))
            {
                found=true;
                toBeDeleted=d;
                break;
            }
        }
        
        if(found==false)
        {
            //throw new DepartMentNotFoundException to be created later
            return;
        }
        else
        {
            boolean inUse=false;
            for(Doctor d: DoctorManager.getDoctorList())
            {
                if(d.getDepartment()!=null && d.getDepartment().getId()==toBeDeleted.getId())
                {
                    inUse=true;
                    break;
                }
            }
            
            if(inUse==true)
            {/*throw departmentInUse expception*/return;}
            depList.remove(toBeDeleted);
            //save to file
            DepartmentFileManager.saveToFile();
        }
    }
    
    public static boolean addDepartment(String name)
    {
        if(name==null || name.trim().equals(""))
            return false;
        else
        {
            name=name.trim();
            for(Department dep:depList)
            {
                if(name.equalsIgnoreCase(dep.getName()))
                    return false;
            }
        }
        
        Department newDepartment = new Department(name );
        depList.add(newDepartment);
        DepartmentFileManager.saveToFile();
        return true;
    }
    
    public static void loadDepartment(String Id, String name){
        
        if(name==null || name.trim().equals(""))
            return;
        Department dep = new Department(Id, name);
        depList.add(dep); 
        
    }
    
    public static Department searchByName(String name) {
        if (name == null) {
            return null;
        }
        String wanted = name.trim().replaceAll("\\s+", " ");
        for (Department d : depList) {
            String current = d.getName().trim().replaceAll("\\s+", " ");
            if (current.equalsIgnoreCase(wanted)) {
                return d;
            }
        }
        return null;
    }
    
    
}
