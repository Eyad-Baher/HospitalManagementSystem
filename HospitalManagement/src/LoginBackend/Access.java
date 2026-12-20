/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LoginBackend;

/**
 *
 * @author HP
 */
public class Access {

    private Access() {
    }

    // screens 
    public static final String OVERVIEW = "OVERVIEW";
    public static final String PATIENTS = "PATIENTS";
    public static final String APPOINTMENTS = "APPOINTMENTS";
    public static final String QUEUE = "QUEUE";
    public static final String PHARMACY = "PHARMACY";
    public static final String BILLING = "BILLING";
    public static final String REPORTS = "REPORTS";

    // permissions 
    public static final String DISPENSE_MEDICATION = "DISPENSE_MEDICATION";
    public static final String RECORD_PAYMENT = "RECORD_PAYMENT";
    public static final String APPLY_DISCOUNT = "APPLY_DISCOUNT";
    public static final String BOOK_APPOINTMENT = "BOOK_APPOINTMENT";
    public static final String RESCHEDULE_APPOINTMENT = "RESCHEDULE_APPOINTMENT";
    public static final String CANCEL_APPOINTMENT = "CANCEL_APPOINTMENT";

}
