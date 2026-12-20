/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Billing;

/**
 *
 * @author Lina Islam
 */
public class InvoiceItem {
    private final String invoiceId;
    private final String description;
    private final int Qty;
    private final double unitPrice;

    public InvoiceItem(String invoiceId, String description, int Qty, double unitPrice) {
        this.invoiceId = invoiceId;
        this.description = description;
        this.Qty = Qty;
        this.unitPrice = unitPrice;
    }
    
    public double getAmount(){
        return Qty * unitPrice;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getDescription() {
        return description;
    }

    public int getQty() {
        return Qty;
    }

    public double getUnitPrice() {
        return unitPrice;
    }
    
    
    
}
