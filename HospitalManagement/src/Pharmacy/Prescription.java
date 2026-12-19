/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Pharmacy;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 *
 * @author Lina Islam
 */
public class Prescription {
    private static int presCount = 0;

    private final String prescriptionId;
    private final String patientId;
    private final String doctorId;
    private final LocalDate date;
    private String presStatus;
    private String rejectionReason;
    private final ArrayList<PrescriptionItem> items;

    
    public Prescription(String patientId, String doctorId, ArrayList<PrescriptionItem> items) {
        this("RX-" + presCount++, patientId, doctorId, LocalDate.now(),"PENDING", "", items);
    }

    public Prescription(String prescriptionId, String patientId, String doctorId,LocalDate date, String status,String rejectionReason, ArrayList<PrescriptionItem> items) {
        this.prescriptionId = prescriptionId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        presStatus= status;
        this.rejectionReason = rejectionReason == null ? "" : rejectionReason;
        this.items = new ArrayList<>(items);

        if (prescriptionId.startsWith("RX-")) {
            int num = Integer.parseInt(prescriptionId.substring(3));
            if (num >= presCount) {
                presCount = num + 1;
            }
        }
    }

    public PrescriptionItem findItem(String medicationId) {
        for (PrescriptionItem item : items) {
            if (item.getMedicationID().equalsIgnoreCase(medicationId)) {
                return item;
            }
        }
        return null;
    }

    public void updateStatus() {
        if (presStatus == null || presStatus.contentEquals("REJECTED") ) {
            return;
        }
        boolean allDone = true;
        boolean anyDone = false;
        for (PrescriptionItem item : items) {
            if (item.getDispensedQty() > 0) anyDone = true;
            if (!item.isFullyDispensed()) allDone = false;
        }
        if (allDone) {
            presStatus = "DISPENSED";
        } else if (anyDone) {
            presStatus = "PARTIAL";
        } else {
            presStatus = "PENDING";
        }
    } 

    public boolean reject(String reason) {
        if (!presStatus.equals("PENDING") || reason == null || reason.isBlank()) {
            return false;
        }
        presStatus = "REJECTED";
        rejectionReason = reason.trim();
        return true;
    }

    public void setPresStatus(String status, String reason) {
        presStatus = status;
        rejectionReason = reason;
    }
    
    public static int getPresCount() {
        return presCount;
    }

    public static void setPresCount(int presCount) {
        Prescription.presCount = presCount;
    }

    public String getPresStatus() {
        return presStatus;
    }

    public void setPresStatus(String presStatus) {
        this.presStatus = presStatus;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public ArrayList<PrescriptionItem> getItems() {
        return items;
    }
    
    
}
