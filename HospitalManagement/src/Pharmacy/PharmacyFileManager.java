/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Pharmacy;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 *
 * @author Lina Islam
 */
public class PharmacyFileManager {
    
   private static final String MEDS_FILE = "medications.csv";
   private static final String PRES_FILE = "prescriptions.csv";
   private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
   
   public static String toCSV(Medication m){
        if(m != null)
        return m.getId()
                + "," + m.getName()
                + "," + m.getCategory()
                + ","+ m.getStock() + ","
                + m.getReorderlevel() + ","
                + m.getUnitPrice();
        else
            return null;
    }
   
    private static String toCSV(Prescription p, PrescriptionItem i) {
        return p.getPrescriptionId() + ","
                + p.getPatientId() + ","
                + p.getDoctorId() + ","
                + p.getDate() + ","
                + p.getPresStatus() + ","
                + p.getRejectionReason() + ","
                + i.getMedicationID() + ","
                + i.getMedicationName() + ","
                + i.getDosage() + ","
                + i.getFrequency() + ","
                + i.getDuration() + ","
                + i.getInstructions() + ","
                + i.getPrescribedQty() + ","
                + i.getDispensedQty() + ","
                + i.getUnitPrice();
    }
    
   public static boolean saveAll(){
       return saveAllMedications() && saveAllPrescriptions();
   }
   
    public static boolean saveAllMedications() {
        Path medsDataPath = Path.of(MEDS_FILE);

        try {
            BufferedWriter fWriter = Files.newBufferedWriter(medsDataPath);

            for (Medication m : PharmacyManager.getMedications()) {
                fWriter.write(toCSV(m));
                fWriter.newLine();

            }
            fWriter.close();
            return true;

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while saving", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

     public static boolean saveAllPrescriptions() {
        Path presDataPath = Path.of(PRES_FILE);

        try {
            BufferedWriter fWriter = Files.newBufferedWriter(presDataPath);

            for (Prescription p : PharmacyManager.getPrescriptions()) {
                for (PrescriptionItem i : p.getItems()) {
                    fWriter.write(toCSV(p, i));
                    fWriter.newLine();
                }
            }
            fWriter.close();
            return true;

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while saving", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
     
      public static void loadMedicationDetails() {
        Path medsDataPath = Path.of(MEDS_FILE);
        if (!Files.exists(medsDataPath)) {   
            return;
        }
        try {
            BufferedReader fReader = Files.newBufferedReader(medsDataPath);
            String line;
            while ((line = fReader.readLine()) != null) {
                
                    Medication m = parseDetails(line);
                    PharmacyManager.getMedications().add(m);
                
            }
            fReader.close();

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while loading", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
      
      public static void loadPrescriptionDetails() {
        Path PresDataPath = Path.of(PRES_FILE);
        if (!Files.exists(PresDataPath)) {   
            return;
        }
        
        String[] header = null;
        ArrayList<PrescriptionItem> items = new ArrayList<>();
        try {
            BufferedReader fReader = Files.newBufferedReader(PresDataPath);
            String line;
            while ((line = fReader.readLine()) != null) {
                
                    String[] itemDetails = line.split(",", -1);
                    PrescriptionItem item = parseItemDetails(itemDetails);

                    if (header != null && !header[0].equals(itemDetails[0])) {   
                        PharmacyManager.getPrescriptions().add(parseDetails(header, items));
                        items = new ArrayList<>();
                    }
                    header = itemDetails;
                    items.add(item);
                 
            }
            if (header != null) {   
                PharmacyManager.getPrescriptions().add(parseDetails(header, items));
            }
            fReader.close();

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error occured while loading", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    
    private static Medication parseDetails(String details) {
        String[] splitDetails = details.split(",", -1);

        String id = splitDetails[0].trim();
        String name = splitDetails[1].trim();
        String category = splitDetails[2].trim();
        int stock = Integer.parseInt(splitDetails[3].trim());
        int reorderLevel = Integer.parseInt(splitDetails[4].trim());
        double unitPrice = Double.parseDouble(splitDetails[5].trim());

        return new Medication(id, name, category, stock, reorderLevel, unitPrice);
    }

    private static PrescriptionItem parseItemDetails(String[] splitDetails) {
        String medicationId = splitDetails[6].trim();
        String medicationName = splitDetails[7].trim();
        String dosage = splitDetails[8].trim();
        String frequency = splitDetails[9].trim();
        String duration = splitDetails[10].trim();
        String instructions = splitDetails[11].trim();
        int prescribedQty = Integer.parseInt(splitDetails[12].trim());
        int dispensedQty = Integer.parseInt(splitDetails[13].trim());
        double unitPrice = Double.parseDouble(splitDetails[14].trim());

        return new PrescriptionItemBuilder()
                .setId(medicationId)
                .setName(medicationName)
                .setDosage(dosage)
                .setFrequency(frequency)
                .setDuration(duration)
                .setInstructions(instructions)
                .setPrescribedAmount(prescribedQty)
                .setDispensedAmount(dispensedQty)
                .setUnitPrice(unitPrice)
                .Build();
    }

    private static Prescription parseDetails(String[] splitDetails, ArrayList<PrescriptionItem> items) {
        String prescriptionId = splitDetails[0].trim();
        String patientId = splitDetails[1].trim();
        String doctorId = splitDetails[2].trim();
        LocalDate date = LocalDate.parse(splitDetails[3].trim(),DATE_FORMAT);
        String status = splitDetails[4].trim();
        String rejectionReason = splitDetails[5].trim();

        return new Prescription(prescriptionId, patientId, doctorId, date, status, rejectionReason, items);
    }
    
}
