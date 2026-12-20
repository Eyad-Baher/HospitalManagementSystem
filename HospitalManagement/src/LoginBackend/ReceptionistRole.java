/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LoginBackend;

/**
 *
 * @author HP
 */
public class ReceptionistRole extends BaseRole{
     public ReceptionistRole() {
        super("Receptionist",
                Access.OVERVIEW,
                Access.PATIENTS,
                Access.APPOINTMENTS,
                Access.QUEUE,
                Access.BOOK_APPOINTMENT,
                Access.RESCHEDULE_APPOINTMENT,
                Access.CANCEL_APPOINTMENT);
    }
}
