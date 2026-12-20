/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Billing;

import java.time.LocalDate;

/**
 *
 * @author Lina Islam
 */
public class Invoice {
    private static int invCount = 0;
    private final String invoiceId;
    private final String patientId;
    private final LocalDate date;
    private double subtotal;
    private double discount;
    private double amountPaid;
    private String status;//PAID , UNPAID , PARTIAL
    
    public Invoice(String patientId, double subtotal, double discount) {
        this("INV-" + ++invCount, patientId, LocalDate.now(), subtotal, discount, 0.0, "UNPAID");
        updateStatus();
    }
    
    public Invoice(String invoiceId, String patientId, LocalDate date, double subtotal,
                   double discount, double amountPaid, String status) {
        this.invoiceId = invoiceId;
        this.patientId = patientId;
        this.date = date;
        this.subtotal = subtotal;
        this.discount = discount;
        this.amountPaid = amountPaid;
        this.status = status;

        if (invoiceId.startsWith("INV-")) {
            int num = Integer.parseInt(invoiceId.substring(4));
            if (num >= invCount) {
                invCount = num + 1;
            }
        }
    }
    
    public double getTotal(){
    return Math.max(0,subtotal-discount);
}
    public double getBalance(){
        return Math.max(0, getTotal() - amountPaid);
    }
    
    public void addPayment(double payment){
        amountPaid+=payment;
    }
    
    public void updateStatus(){
        if(getBalance()==0)
            status = "PAID";
        else if(amountPaid>0)
            status = "PARTIAL";
        else 
            status = "UNPAID";
    }

    public static int getInvCount() {
        return invCount;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getPatientId() {
        return patientId;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscount() {
        return discount;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public String getStatus() {
        return status;
    }

    public static void setInvCount(int invCount) {
        Invoice.invCount = invCount;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public void setStatus(String status) {
        this.status = status;
    }
      
    
}
