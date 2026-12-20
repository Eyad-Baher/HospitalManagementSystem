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
public class Payment {
    private static int payCount = 0;

    private final String paymentId;
    private final String invoiceId;
    private final double amount;
    private final String method; // CASH, CARD, INSURANCE
    private final LocalDate date;
    
    public Payment(String paymentId, String invoiceId, double amount, String method, LocalDate date) {
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.method = method;
        this.date = date;
        if (paymentId.startsWith("PAY-")) {
            int num = Integer.parseInt(paymentId.substring(4));
            if (num >= payCount) {
                payCount = num +1 ;
            }
        }    
    }
   
    public Payment(String invoiceId, double amount, String method) {
        this("PAY-" + ++payCount, invoiceId, amount, method, LocalDate.now());
    }

    public static int getPayCount() {
        return payCount;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public double getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public LocalDate getDate() {
        return date;
    }
    
    
    
    
    
}
