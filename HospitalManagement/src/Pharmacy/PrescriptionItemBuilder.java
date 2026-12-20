/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Pharmacy;

/**
 *
 * @author Lina Islam
 */
public class PrescriptionItemBuilder {
    private String id,name,dosage,frequency,duration,instructions;
    private int prescribedAmount,dispensedAmount;
    private double unitPrice;

    public PrescriptionItemBuilder setId(String id) {
        this.id = id;
        return this;
    }

    public PrescriptionItemBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public PrescriptionItemBuilder setDosage(String dosage) {
        this.dosage = dosage;
        return this;
    }

    public PrescriptionItemBuilder setFrequency(String frequency) {
        this.frequency = frequency;
        return this;
    }

    public PrescriptionItemBuilder setDuration(String duration) {
        this.duration = duration;
        return this;
    }

    public PrescriptionItemBuilder setInstructions(String instructions) {
        this.instructions = instructions;
        return this;
    }

    public PrescriptionItemBuilder setPrescribedAmount(int prescribedAmount) {
        this.prescribedAmount = prescribedAmount;
        return this;
    }

    public PrescriptionItemBuilder setDispensedAmount(int dispensedAmount) {
        this.dispensedAmount= dispensedAmount;
        return this;
    }

    public PrescriptionItemBuilder setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
        return this;
    }
    
    public PrescriptionItem Build(){
        return new PrescriptionItem(id ,name, dosage, frequency, duration,instructions, prescribedAmount, dispensedAmount,unitPrice);
    }
    
}
