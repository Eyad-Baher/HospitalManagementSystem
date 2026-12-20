/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Pharmacy;

import Billing.BillingManager;
import DasboardService.Events;
import Patient.PatientManager;
import DasboardService.HospitalEvents;
import java.util.ArrayList;

/**
 *
 * @author Lina Islam
 */
public class PharmacyManager {

    private static ArrayList<Medication> medications = new ArrayList<>();
    private static ArrayList<Prescription> prescriptions = new ArrayList<>();

    public static ArrayList<Medication> getMedications() {
        return medications;
    }

    public static ArrayList<Prescription> getPrescriptions() {
        return prescriptions;
    }

    public static void load() {
        medications.clear();
        prescriptions.clear();
        PharmacyFileManager.loadMedicationDetails();
        PharmacyFileManager.loadPrescriptionDetails();
    }

    public static Medication searchMedicationById(String id) {
        for (Medication m : medications) {
            if (m.getId().equals(id)) {
                return m;
            }
        }
        return null;
    }

    public static ArrayList<Medication> getLowStockMedications() {
        ArrayList<Medication> result = new ArrayList<>();
        for (Medication m : medications) {
            if (m.getStock() <= m.getReorderlevel()) {
                result.add(m);
            }
        }
        return result;
    }

    public static Prescription searchPrescriptionById(String id) {
        for (Prescription p : prescriptions) {
            if (p.getPrescriptionId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public static String addMedication(String name, String category, int stock, int reorderLevel, double unitPrice) {
        if (name == null || name.isBlank()) {
            return "Medication name is required.";
        }
        if (category == null || category.isBlank()) {
            return "Category is required.";
        }
        if (stock < 0 || reorderLevel < 0) {
            return "Stock and reorder level cannot be negative.";
        }
        if (!(unitPrice > 0)) {
            return "Unit price must be greater than 0.";
        }
        for (Medication m : medications) {
            if (m.getName().equalsIgnoreCase(name.trim())) {
                return "This medication already exists.";
            }
        }
        Medication med = new Medication(name.trim(), category.trim(), stock, reorderLevel, unitPrice);
        medications.add(med);
        if (!PharmacyFileManager.saveAllMedications()) {
            medications.remove(med);
            return "Could not save the data. The medication was not added.";
        }
        return null;
    }

    public static String addStock(String medicationId, int amount) {
        Medication med = searchMedicationById(medicationId);
        if (med == null) {
            return "Medication not found.";
        }
        if (amount <= 0) {
            return "Quantity must be greater than 0.";
        }
        int oldStock = med.getStock();
        med.addStock(amount);
        if (!PharmacyFileManager.saveAllMedications()) {
            med.setStock(oldStock);
            return "Could not save the data. The stock was not changed.";
        }
        return null;
    }

    public static ArrayList<Prescription> getPendingPrescriptions() {
        ArrayList<Prescription> result = new ArrayList<>();
        for (Prescription p : prescriptions) {
            if (p.getPresStatus().equals("PENDING") || p.getPresStatus().equals("PARTIAL")) {
                result.add(p);
            }
        }
        return result;
    }

    public static String dispense(String prescriptionId, String medicationId, int quantity) {
        Prescription p = searchPrescriptionById(prescriptionId);
        if (p == null) {
            return "Prescription not found.";
        }
        if (!p.getPresStatus().equals("PENDING") && !p.getPresStatus().equals("PARTIAL")) {
            return "This prescription is already " + p.getPresStatus() + ".";
        }
        PrescriptionItem item = p.findItem(medicationId);
        if (item == null) {
            return "This medication is not on the prescription.";
        }
        Medication med = searchMedicationById(item.getMedicationID());
        if (med == null) {
            return "Medication is not in the inventory.";
        }
        if (quantity <= 0) {
            return "Quantity must be greater than 0.";
        }
        if (quantity > item.getRemainingQty()) {
            return "Only " + item.getRemainingQty() + " units are still needed for this prescription.";
        }
        if (quantity > med.getStock()) {
            return "Not enough stock. Available: " + med.getStock() + ".";
        }

        String oldStatus = p.getPresStatus();
        med.deductStock(quantity);
        item.addDispensed(quantity);
        p.updateStatus();

        if (!(PharmacyFileManager.saveAllMedications() && PharmacyFileManager.saveAllPrescriptions())) {   // undo everything if saving fails
            med.addStock(quantity);
            item.setDispensedQty(item.getDispensedQty() - quantity);
            p.setPresStatus(oldStatus, p.getRejectionReason());
            return "Could not save the data. Nothing was dispensed.";
        }
        HospitalEvents.publish(new Events("Dispensed " + quantity + " x " + item.getMedicationName()
                + " (" + prescriptionId + ")", Events.LEVEL_ACTIVITY, Events.LEVEL_COUNTERS));
        if (p.getPresStatus().equals("DISPENSED")) {          // fully dispensed -> goes on the patient's invoice
            String billingError = BillingManager.billPrescription(p);
            if (billingError != null) {
                System.err.println("Billing: " + billingError);
            }
        }
        return null;
    }

    /**
     * Creates a new PENDING prescription (this is what the doctor does after a consultation).
     * Returns an error message, or null when it was saved.
     */
    public static String addPrescription(String patientId, String doctorId, ArrayList<PrescriptionItem> items) {
        if (PatientManager.searchById(patientId) == null) {
            return "Patient not found.";
        }
        if (doctorId == null || doctorId.isBlank()) {
            return "Doctor is required.";
        }
        if (items == null || items.isEmpty()) {
            return "Add at least one medication.";
        }
        ArrayList<String> seen = new ArrayList<>();
        for (PrescriptionItem i : items) {
            if (searchMedicationById(i.getMedicationID()) == null) {
                return i.getMedicationName() + " is not in the inventory.";
            }
            if (i.getPrescribedQty() <= 0) {
                return "Quantity must be greater than 0 for " + i.getMedicationName() + ".";
            }
            if (seen.contains(i.getMedicationID())) {
                return i.getMedicationName() + " is on the prescription twice.";
            }
            seen.add(i.getMedicationID());
            for (String text : new String[]{i.getDosage(), i.getFrequency(), i.getDuration(), i.getInstructions()}) {
                if (text.contains(",")) {
                    return "Dosage, frequency, duration and instructions cannot contain commas.";
                }
            }
        }
        Prescription rx = new Prescription(patientId, doctorId, items);
        prescriptions.add(rx);
        if (!PharmacyFileManager.saveAllPrescriptions()) {
            prescriptions.remove(rx);
            return "Could not save the data. The prescription was not created.";
        }
        HospitalEvents.publish(new Events("Prescription " + rx.getPrescriptionId() + " created for " + patientId,
                Events.LEVEL_ACTIVITY));
        return null;
    }

    /** Removes every prescription of a patient (used when the patient is deleted). */
    public static void deleteForPatient(String patientId) {
        if (prescriptions.removeIf(p -> p.getPatientId().equals(patientId))) {
            PharmacyFileManager.saveAllPrescriptions();
        }
    }

    public static String rejectPrescription(String prescriptionId, String reason) {
        Prescription p = searchPrescriptionById(prescriptionId);
        if (p == null) {
            return "Prescription not found.";
        }
        if (reason == null || reason.isBlank()) {
            return "Please enter a reason.";
        }
        if (!p.reject(reason)) {
            return "Only a prescription with nothing dispensed can be rejected.";
        }
        if (!PharmacyFileManager.saveAllPrescriptions()) {
            p.setPresStatus("PENDING", "");
            return "Could not save the data. The prescription was not rejected.";
        }

        return null;
    }

    public static double getDispensedCost(Prescription p) {
        double total = 0;
        for (PrescriptionItem i : p.getItems()) {
            total += i.getDispensedQty() * i.getUnitPrice();
        }
        return total;
    }

}
