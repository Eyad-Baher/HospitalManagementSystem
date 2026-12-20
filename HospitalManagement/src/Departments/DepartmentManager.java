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
