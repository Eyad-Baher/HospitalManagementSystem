/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Contacts;

/**
 *
 * @author HP
 */
public class EmergencyContact {
    
    private String contactname;
    private String contactNumber;

    public EmergencyContact(String contactname, String contactNumber) {
        this.contactname = contactname;
        this.contactNumber = contactNumber;
    }

    public String getContactname() {
        return contactname;
    }

    public void setContactname(String contactname) {
        this.contactname = contactname;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }
    
    
    
}
