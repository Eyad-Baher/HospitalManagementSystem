/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LoginBackend;

/**
 *
 * @author HP
 */
public class AccountantRole extends BaseRole {

    public AccountantRole() {
        super("Accountant",
                Access.OVERVIEW,
                Access.BILLING,
                Access.REPORTS,
                Access.RECORD_PAYMENT,
                Access.APPLY_DISCOUNT);
    }
}
