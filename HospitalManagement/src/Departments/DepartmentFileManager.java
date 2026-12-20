/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Departments;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JOptionPane;

/**
 *
 * @author maria
 */
public class DepartmentFileManager {
    public static final String DFILENAME = "DepartmentDetails.csv";
    public static int finalID ;
    
    public static String toCSV(Department department){
        if(department != null)
        return department.getId()+ "," + department.getName();
        else
            return null;
    }
    
    private static void parseDetails(String line)
    {
        String[] splitDetails=line.trim().split(",");
        String departmentId=splitDetails[0];
        String departmentName=splitDetails[1];
        DepartmentManager.loadDepartment(departmentId, departmentName);
        finalID=Department.getIntegerId(departmentId);
    }
    
    public static void readFile()
    {
         String line;
         DepartmentManager.getDepList().clear();
         finalID=0;
        try {
           
            BufferedReader freader = new BufferedReader(new FileReader(DFILENAME));
            while((line=freader.readLine()) != null){
                parseDetails(line);
                
            }
            Department.setDepartmentCount(finalID);
            freader.close();
            
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error while loading departments", "Error", JOptionPane.WARNING_MESSAGE);
            }
        
    }
    
    
    public static void saveToFile(){
         
        try {
            BufferedWriter fwriter = new BufferedWriter(new FileWriter(DFILENAME));
            for (Department dep: DepartmentManager.getDepList())
            {
                String depDetails = toCSV(dep);
                fwriter.write(depDetails);
                fwriter.newLine();
                
            } fwriter.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while loading", "Error", JOptionPane.ERROR_MESSAGE);
        }
        
    }
}
