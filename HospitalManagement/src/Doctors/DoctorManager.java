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
