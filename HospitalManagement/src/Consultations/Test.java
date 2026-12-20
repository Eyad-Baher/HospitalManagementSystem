/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Consultations;

/**
 *
 * @author maria
 */
public class Test {
    private String testName;
    private String notes;
    
    public Test(String testName, String notes)
    {
        this.testName=testName;
        this.notes=notes;
    }

    public String getTestName() {
        return testName;
    }

    public String getTestNotes() {
        return notes;
    }
    
    public String printTestInfo()
    {
        return "Test: "+testName+":\n"+"Notes: "+notes;
    }
}
