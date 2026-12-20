/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Billing;

import DasboardService.Events;
import DasboardService.HospitalEvents;
import Pharmacy.PharmacyManager;
import Pharmacy.Prescription;
import Pharmacy.PrescriptionItem;
import java.util.ArrayList;

/**
 *
 * @author Lina Islam
 */
public class BillingManager {

    private static ArrayList<Invoice> invoices = new ArrayList<>();
    private static ArrayList<InvoiceItem> invoiceItems = new ArrayList<>();
    private static ArrayList<Payment> payments = new ArrayList<>();

    public static ArrayList<Invoice> getInvoices() {
        return invoices;
    }

    public static ArrayList<InvoiceItem> getInvoiceItems() {
        return invoiceItems;
    }

    public static ArrayList<Payment> getPayments() {
        return payments;
    }

    public static void load() {
        invoices.clear();
        invoiceItems.clear();
        payments.clear();
        BillingFileManager.loadInvoiceDetails();
        BillingFileManager.loadInvoiceItemDetails();
        BillingFileManager.loadPaymentDetails();
    }

    public static Invoice searchInvoiceById(String id) {
        for (Invoice inv : invoices) {
            if (inv.getInvoiceId().equals(id)) {
                return inv;
            }
        }
        return null;
    }

    public static ArrayList<Invoice> searchInvoices(String text) {
        ArrayList<Invoice> result = new ArrayList<>();
        String t = text == null ? "" : text.trim().toLowerCase();
        for (Invoice inv : invoices) {
            if (inv.getInvoiceId().toLowerCase().contains(t) || inv.getPatientId().toLowerCase().contains(t)) {
                result.add(inv);
            }
        }
        return result;
    }

    public static ArrayList<InvoiceItem> getItemsOfInvoice(String invoiceId) {
        ArrayList<InvoiceItem> result = new ArrayList<>();
        for (InvoiceItem i : invoiceItems) {
            if (i.getInvoiceId().equals(invoiceId)) {
                result.add(i);
            }
        }
        return result;
    }

    public static ArrayList<Payment> getPaymentsOfInvoice(String invoiceId) {
        ArrayList<Payment> result = new ArrayList<>();
        for (Payment p : payments) {
            if (p.getInvoiceId().equals(invoiceId)) {
                result.add(p);
            }
        }
        return result;
    }

    public static String addMedicationCharges(String invoiceId, String prescriptionId) {
        Invoice inv = searchInvoiceById(invoiceId);
        if (inv == null) {
            return "Invoice not found.";
        }
        if (inv.getStatus().equals("PAID")) {
            return "This invoice is already paid.";
        }
        Prescription p = PharmacyManager.searchPrescriptionById(prescriptionId);
        if (p == null) {
            return "Prescription not found.";
        }
        if (!p.getPatientId().equals(inv.getPatientId())) {
            return "This prescription belongs to another patient.";
        }
        if (!p.getPresStatus().equals("DISPENSED")) {
            return "Only a fully dispensed prescription can be billed (this one is " + p.getPresStatus() + ").";
        }
        for (InvoiceItem i : getItemsOfInvoice(invoiceId)) {
            if (i.getDescription().contains("(" + p.getPrescriptionId() + ")")) {
                return "This prescription is already on the invoice.";
            }
        }
        double oldSubtotal = inv.getSubtotal();
        String oldStatus = inv.getStatus();
        ArrayList<InvoiceItem> added = new ArrayList<>();
        for (PrescriptionItem pi : p.getItems()) {
            if (pi.getDispensedQty() > 0) {
                InvoiceItem item = new InvoiceItem(invoiceId,
                        "Medication: " + pi.getMedicationName() + " (" + p.getPrescriptionId() + ")",
                        pi.getDispensedQty(), pi.getUnitPrice());
                invoiceItems.add(item);
                added.add(item);
            }
        }
        inv.setSubtotal(calculateSubtotal(invoiceId));
        refreshStatus(inv);
        if (!(BillingFileManager.saveAllInvoices() && BillingFileManager.saveAllInvoiceItems())) {
            invoiceItems.removeAll(added);
            inv.setSubtotal(oldSubtotal);
            inv.setStatus(oldStatus);
            return "Could not save the data. The medication charges were not added.";
        }
        return null;
    }

    public static String setDiscount(String invoiceId, double discount) {
        Invoice inv = searchInvoiceById(invoiceId);
        if (inv == null) {
            return "Invoice not found.";
        }
        if (inv.getStatus().equals("PAID")) {
            return "This invoice is already paid.";
        }
        if (!(discount >= 0) || Double.isInfinite(discount)) {
            return "Discount cannot be negative.";
        }
        discount = round2(discount);
        if (discount > inv.getSubtotal()) {
            return "Discount cannot be more than the subtotal (" + inv.getSubtotal() + ").";
        }
        if (round2(inv.getSubtotal() - discount) < inv.getAmountPaid()) {
            return "Discount is too large: the patient has already paid " + inv.getAmountPaid() + ".";
        }
        double oldDiscount = inv.getDiscount();
        String oldStatus = inv.getStatus();
        inv.setDiscount(discount);
        refreshStatus(inv);
        if (!BillingFileManager.saveAllInvoices()) {
            inv.setDiscount(oldDiscount);
            inv.setStatus(oldStatus);
            return "Could not save the data. The discount was not applied.";
        }
        return null;
    }

    public static String recordPayment(String invoiceId, double amount, PaymentStrategy method) {
        Invoice inv = searchInvoiceById(invoiceId);
        if (inv == null) {
            return "Invoice not found.";
        }
        if (inv.getStatus().equals("PAID")) {
            return "This invoice is already paid.";
        }
        if (!(amount > 0)) {
            return "Payment amount must be greater than 0.";
        }
        amount = round2(amount);
        if (amount <= 0) {
            return "Payment amount must be greater than 0.";
        }
        if (amount > round2(inv.getBalance())) {
            return "Payment is more than the remaining balance (" + round2(inv.getBalance()) + ").";
        }
        if (method == null) {
            return "Payment method is required.";
        }
        double oldPaid = inv.getAmountPaid();
        String oldStatus = inv.getStatus();
        method.process(amount);
        Payment payment = new Payment(invoiceId, amount, method.getMethodName());
        payments.add(payment);
        inv.setAmountPaid(round2(oldPaid + amount));
        refreshStatus(inv);
        if (!(BillingFileManager.saveAllInvoices() && BillingFileManager.saveAllPayments())) {
            payments.remove(payment);
            inv.setAmountPaid(oldPaid);
            inv.setStatus(oldStatus);
            return "Could not save the data. The payment was not recorded.";
        }
        HospitalEvents.publish(new Events("Payment of " + String.format("%.2f", amount)
                + " received for " + invoiceId, Events.LEVEL_ACTIVITY, Events.LEVEL_COUNTERS));
        return null;
    }

    // checks one invoice item; returns an error message or null
    private static String itemValidation(String description, int quantity, double unitPrice) {
        if (description == null || description.isBlank()) {
            return "Description is required.";
        }
        if (description.contains(",")) {
            return "Description cannot contain commas.";
        }
        if (quantity <= 0) {
            return "Quantity must be greater than 0.";
        }
        if (!(unitPrice > 0)) {
            return "Unit price must be greater than 0.";
        }
        return null;
    }

    private static double calculateSubtotal(String invoiceId) {
        double sum = 0;
        for (InvoiceItem i : invoiceItems) {
            if (i.getInvoiceId().equals(invoiceId)) {
                sum += i.getAmount();
            }
        }
        return round2(sum);
    }

    private static void refreshStatus(Invoice inv) {
        if (round2(inv.getBalance()) == 0) {
            inv.setStatus("PAID");
        } else if (inv.getAmountPaid() > 0) {
            inv.setStatus("PARTIAL");
        } else {
            inv.setStatus("UNPAID");
        }
    }

    // Helper for precision errors
    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

}
