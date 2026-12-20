/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LoginBackend;

/**
 *
 * @author HP
 */
public class DoctorRole extends BaseRole {

    public DoctorRole() {
        super("Doctor",
                Access.OVERVIEW,
                Access.PATIENTS,
                Access.APPOINTMENTS,
                Access.QUEUE);
    }
}
