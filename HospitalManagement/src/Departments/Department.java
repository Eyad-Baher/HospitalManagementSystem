/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Departments;

/**
 *
 * @author HP
 */
public class Department {

    private final String Id;
    private String name;
    private static int departmentCount=0;

    public Department(String name) {
        this.name = name;
        this.Id=generateDepId();
        departmentCount++;
    }
    
    public Department(String Id, String name)
    {
        this.Id=Id;
        this.name=name;
    }
    
    public static String generateDepId()
    {
        String Id="Dep-"+departmentCount;
        return Id;
    }

    public String getId() {
        return Id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    
    public String getDepartmentId() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
}
