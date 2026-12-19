/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Pharmacy;

/**
 *
 * @author Lina Islam
 */
public class PrescriptionItem {
    private final String medicationID;
    private final String medicationName;
    private final String dosage;
    private final String frequency;
    private final String duration;
    private final String instructions;
    private final int prescribedQty;
    private int dispensedQty;
    private final double unitPrice;

    public PrescriptionItem(String medicationID, String medicationName, String dosage, String frequency, String duration, String instructions, int prescribedQty, int dispensedQty, double unitPrice) {
        this.medicationID = medicationID;
        this.medicationName = medicationName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.instructions = instructions;
        this.prescribedQty = prescribedQty;
        this.dispensedQty=dispensedQty;
        this.unitPrice = unitPrice;
    }

    public int getDispensedQty() {
        return dispensedQty;
    }

    public void setDispensedQty(int dispensedQty) {
        this.dispensedQty = dispensedQty;
    }

    public String getMedicationID() {
        return medicationID;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public String getDosage() {
        return dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public String getDuration() {
        return duration;
    }

    public String getInstructions() {
        return instructions;
    }

    public int getPrescribedQty() {
        return prescribedQty;
    }

    public double getUnitPrice() {
        return unitPrice;
    }
    
    public boolean isFullyDispensed(){
        return dispensedQty>=prescribedQty;
    }
    public int getRemainingQty(){
        if (this.isFullyDispensed())
            return 0;
        else
            return prescribedQty - dispensedQty;
    }
    
    public void addDispensed(int amount){
        dispensedQty+=amount;
    }
    
}
