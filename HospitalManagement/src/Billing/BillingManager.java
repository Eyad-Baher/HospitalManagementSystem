/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Billing;

import Appointments.Appointment;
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

    /** Charged to the patient's invoice every time a consultation is finished. Change it here. */
    public static final double CONSULTATION_FEE = 200.00;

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

    /** The patient's newest invoice that is not fully paid yet, or null. */
    public static Invoice findOpenInvoice(String patientId) {
        Invoice open = null;
        for (Invoice inv : invoices) {
            if (inv.getPatientId().equals(patientId) && !inv.getStatus().equals("PAID")) {
                open = inv;                       // the list is in creation order, so the last one is the newest
            }
        }
        return open;
    }

    /** True if some invoice item already carries this tag, e.g. "(A-1-21122026)" or "(RX-3)". */
    private static boolean alreadyBilled(String prefix, String id) {
        for (InvoiceItem i : invoiceItems) {
            if (i.getDescription().startsWith(prefix) && i.getDescription().contains("(" + id + ")")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds the consultation fee of a finished appointment to the patient's open invoice
     * (a new invoice is created when there is none). Safe to call twice for the same appointment.
     * Returns an error message, or null when it worked.
     */
    public static String chargeConsultation(Appointment a) {
        if (a == null) {
            return "Appointment not found.";
        }
        if (alreadyBilled("Consultation", a.getAppointmentID())) {
            return null;
        }
        Invoice inv = findOpenInvoice(a.getPatientID());
        boolean created = false;
        if (inv == null) {
            inv = new Invoice(a.getPatientID(), 0, 0);
            invoices.add(inv);
            created = true;
        }
        double oldSubtotal = inv.getSubtotal();
        String oldStatus = inv.getStatus();
        InvoiceItem item = new InvoiceItem(inv.getInvoiceId(),
                "Consultation (" + a.getAppointmentID() + ")", 1, CONSULTATION_FEE);
        invoiceItems.add(item);
        inv.setSubtotal(calculateSubtotal(inv.getInvoiceId()));
        refreshStatus(inv);
        if (!(BillingFileManager.saveAllInvoices() && BillingFileManager.saveAllInvoiceItems())) {
            invoiceItems.remove(item);
            if (created) {
                invoices.remove(inv);
            } else {
                inv.setSubtotal(oldSubtotal);
                inv.setStatus(oldStatus);
            }
            return "Could not save the data. The consultation was not billed.";
        }
        HospitalEvents.publish(new Events("Consultation charged on " + inv.getInvoiceId(),
                Events.LEVEL_ACTIVITY, Events.LEVEL_COUNTERS));
        return null;
    }

    /**
     * Puts a fully dispensed prescription on the patient's open invoice (creating one if needed).
     * Safe to call twice for the same prescription. Returns an error message, or null.
     */
    public static String billPrescription(Prescription p) {
        if (p == null) {
            return "Prescription not found.";
        }
        if (alreadyBilled("Medication", p.getPrescriptionId())) {
            return null;
        }
        Invoice inv = findOpenInvoice(p.getPatientId());
        boolean created = false;
        if (inv == null) {
            inv = new Invoice(p.getPatientId(), 0, 0);
            invoices.add(inv);
            created = true;
        }
        String error = addMedicationCharges(inv.getInvoiceId(), p.getPrescriptionId());
        if (error != null && created) {
            invoices.remove(inv);
        }
        return error;
    }

    /** Removes every invoice, invoice item and payment of a patient (used when the patient is deleted). */
    public static void deleteForPatient(String patientId) {
        ArrayList<String> ids = new ArrayList<>();
        for (Invoice inv : invoices) {
            if (inv.getPatientId().equals(patientId)) {
                ids.add(inv.getInvoiceId());
            }
        }
        if (ids.isEmpty()) {
            return;
        }
        invoices.removeIf(i -> ids.contains(i.getInvoiceId()));
        invoiceItems.removeIf(i -> ids.contains(i.getInvoiceId()));
        payments.removeIf(p -> ids.contains(p.getInvoiceId()));
        BillingFileManager.saveAll();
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
