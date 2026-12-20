/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LoginBackend;

/**
 *
 * @author HP
 */
public class PharmacistRole extends BaseRole {

    public PharmacistRole() {
        super("Pharmacist",
                Access.OVERVIEW,
                Access.PHARMACY,
                Access.DISPENSE_MEDICATION);
    }
}
