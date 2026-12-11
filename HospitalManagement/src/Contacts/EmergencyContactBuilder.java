/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Contacts;

/**
 *
 * @author HP
 */
public class EmergencyContactBuilder {

    private String contactname;
    private String contactNumber;
    
    public EmergencyContactBuilder setContactName(String contactName)
    {
        this.contactname = contactName;
        return this;
    }
    
    public EmergencyContactBuilder setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
        return this;
        
    }
    
    public EmergencyContact build()
    {
        return new EmergencyContact(contactname, contactNumber);
    }

}
