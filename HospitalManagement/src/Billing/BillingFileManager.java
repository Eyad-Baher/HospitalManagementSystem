/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Billing;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;

/**
 *
 * @author Lina Islam
 */
public class BillingFileManager {
    private static final String INVOICES_FILE = "invoices.csv";
    private static final String ITEMS_FILE = "invoice_items.csv";
    private static final String PAYMENTS_FILE = "payments.csv";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static String toCSV(Invoice inv) {
        return inv.getInvoiceId() + ","
                + inv.getPatientId() + ","
                + inv.getDate() + ","
                + inv.getSubtotal() + ","
                + inv.getDiscount() + ","
                + inv.getAmountPaid() + ","
                + inv.getStatus();
    }

    private static String toCSV(InvoiceItem it) {
        return it.getInvoiceId() + ","
                + it.getDescription() + ","
                + it.getQty() + ","
                + it.getUnitPrice();
    }

    private static String toCSV(Payment p) {
        return p.getPaymentId() + ","
                + p.getInvoiceId() + ","
                + p.getAmount() + ","
                + p.getMethod() + ","
                + p.getDate();
    }
    
    public static boolean saveAll() {
        return saveAllInvoices() && saveAllInvoiceItems() && saveAllPayments();
    }

    public static boolean saveAllInvoices() {
        Path invoicesDataPath = Path.of(INVOICES_FILE);
        try {
            BufferedWriter fWriter = Files.newBufferedWriter(invoicesDataPath);
            for (Invoice inv : BillingManager.getInvoices()) {
                fWriter.write(toCSV(inv));
                fWriter.newLine();
            }
            fWriter.close();
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while saving", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public static boolean saveAllInvoiceItems() {
        Path itemsDataPath = Path.of(ITEMS_FILE);
        try {
            BufferedWriter fWriter = Files.newBufferedWriter(itemsDataPath);
            for (InvoiceItem i : BillingManager.getInvoiceItems()) {
                fWriter.write(toCSV(i));
                fWriter.newLine();
            }
            fWriter.close();
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while saving", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public static boolean saveAllPayments() {
        Path paymentsDataPath = Path.of(PAYMENTS_FILE);
        try {
            BufferedWriter fWriter = Files.newBufferedWriter(paymentsDataPath);
            for (Payment p : BillingManager.getPayments()) {
                fWriter.write(toCSV(p));
                fWriter.newLine();
            }
            fWriter.close();
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while saving", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    public static void loadInvoiceDetails() {
        Path invoicesDataPath = Path.of(INVOICES_FILE);
        if (!Files.exists(invoicesDataPath)) {
            return;
        }
        try {
            BufferedReader fReader = Files.newBufferedReader(invoicesDataPath);
            String line;
            while ((line = fReader.readLine()) != null) {
                Invoice inv = parseInvoiceDetails(line);
                BillingManager.getInvoices().add(inv);
            }
            fReader.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while loading", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void loadInvoiceItemDetails() {
        Path itemsDataPath = Path.of(ITEMS_FILE);
        if (!Files.exists(itemsDataPath)) {
            return;
        }
        try {
            BufferedReader fReader = Files.newBufferedReader(itemsDataPath);
            String line;
            while ((line = fReader.readLine()) != null) {
                InvoiceItem item = parseItemDetails(line);
                BillingManager.getInvoiceItems().add(item);
            }
            fReader.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while loading", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void loadPaymentDetails() {
        Path paymentsDataPath = Path.of(PAYMENTS_FILE);
        if (!Files.exists(paymentsDataPath)) {
            return;
        }
        try {
            BufferedReader fReader = Files.newBufferedReader(paymentsDataPath);
            String line;
            while ((line = fReader.readLine()) != null) {
                Payment p = parsePaymentDetails(line);
                BillingManager.getPayments().add(p);
            }
            fReader.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while loading", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static Invoice parseInvoiceDetails(String details) {
        String[] splitDetails = details.split(",", -1);

        String invoiceId = splitDetails[0].trim();
        String patientId = splitDetails[1].trim();
        LocalDate date = LocalDate.parse(splitDetails[2].trim(), DATE_FORMAT);
        double subtotal = Double.parseDouble(splitDetails[3].trim());
        double discount = Double.parseDouble(splitDetails[4].trim());
        double amountPaid = Double.parseDouble(splitDetails[5].trim());
        String status = splitDetails[6].trim();

        return new Invoice(invoiceId, patientId, date, subtotal, discount, amountPaid, status);
    }

    private static InvoiceItem parseItemDetails(String details) {
        String[] splitDetails = details.split(",", -1);

        String invoiceId = splitDetails[0].trim();
        String description = splitDetails[1].trim();
        int qty = Integer.parseInt(splitDetails[2].trim());
        double unitPrice = Double.parseDouble(splitDetails[3].trim());

        return new InvoiceItem(invoiceId, description, qty, unitPrice);
    }

    private static Payment parsePaymentDetails(String details) {
        String[] splitDetails = details.split(",", -1);

        String paymentId = splitDetails[0].trim();
        String invoiceId = splitDetails[1].trim();
        double amount = Double.parseDouble(splitDetails[2].trim());
        String method = splitDetails[3].trim();
        LocalDate date = LocalDate.parse(splitDetails[4].trim(), DATE_FORMAT);

        return new Payment(paymentId, invoiceId, amount, method, date);
    }
    
    
    
    
}  
    
    
    
    
    
    

