package GUIScreens;

import Patient.Patient;
import Pharmacy.Medication;
import Pharmacy.PharmacyManager;
import Pharmacy.PrescriptionItem;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * Where the doctor writes a prescription for a patient after a consultation.
 * Built in code (no .form file). Saving creates a PENDING prescription that the
 * pharmacist then sees in the Pharmacy screen.
 */
public class PrescriptionWindow extends JDialog {

    private final Patient patient;
    private final String doctorId;
    private final ArrayList<PrescriptionItem> items = new ArrayList<>();

    private final JComboBox<Medication> medicationBox = new JComboBox<>();
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
    private final JTextField dosageField = new JTextField();
    private final JTextField frequencyField = new JTextField();
    private final JTextField durationField = new JTextField();
    private final JTextField instructionsField = new JTextField();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Medication", "Dosage", "Frequency", "Duration", "Qty"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public PrescriptionWindow(java.awt.Frame parent, Patient patient, String doctorId) {
        super(parent, "New Prescription", true);
        this.patient = patient;
        this.doctorId = doctorId;

        for (Medication m : PharmacyManager.getMedications()) {
            medicationBox.addItem(m);
        }

        JLabel header = new JLabel("Prescription for " + patient.getPatientFirstName() + " "
                + patient.getPatientLastName() + " (" + patient.getPatientId() + ")  -  Doctor " + doctorId);
        header.setFont(header.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10));
        form.add(new JLabel("Medication:"));
        form.add(medicationBox);
        form.add(new JLabel("Quantity:"));
        form.add(quantitySpinner);
        form.add(new JLabel("Dosage (e.g. 500mg):"));
        form.add(dosageField);
        form.add(new JLabel("Frequency (e.g. twice daily):"));
        form.add(frequencyField);
        form.add(new JLabel("Duration (e.g. 5 days):"));
        form.add(durationField);
        form.add(new JLabel("Instructions (optional):"));
        form.add(instructionsField);

        JButton addButton = new JButton("Add Medication");
        addButton.addActionListener(e -> addItem());
        JButton removeButton = new JButton("Remove Selected");
        removeButton.addActionListener(e -> removeSelected());
        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        addBar.add(removeButton);
        addBar.add(addButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(header, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(addBar, BorderLayout.SOUTH);

        JButton save = new JButton("Save Prescription");
        save.addActionListener(e -> save());
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottom.add(cancel);
        bottom.add(save);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setSize(720, 560);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void addItem() {
        Medication m = (Medication) medicationBox.getSelectedItem();
        if (m == null) {
            JOptionPane.showMessageDialog(this, "There are no medications in the pharmacy yet.");
            return;
        }
        String dosage = dosageField.getText().trim();
        String frequency = frequencyField.getText().trim();
        String duration = durationField.getText().trim();
        String instructions = instructionsField.getText().trim();
        if (dosage.isEmpty() || frequency.isEmpty() || duration.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Dosage, frequency and duration are required.");
            return;
        }
        for (PrescriptionItem i : items) {
            if (i.getMedicationID().equals(m.getId())) {
                JOptionPane.showMessageDialog(this, m.getName() + " is already on this prescription.");
                return;
            }
        }
        int qty = (Integer) quantitySpinner.getValue();
        items.add(new PrescriptionItem(m.getId(), m.getName(), dosage, frequency, duration,
                instructions, qty, 0, m.getUnitPrice()));
        tableModel.addRow(new Object[]{m.getName(), dosage, frequency, duration, qty});
        dosageField.setText("");
        frequencyField.setText("");
        durationField.setText("");
        instructionsField.setText("");
        quantitySpinner.setValue(1);
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a medication in the table first.");
            return;
        }
        items.remove(row);
        tableModel.removeRow(row);
    }

    private void save() {
        String error = PharmacyManager.addPrescription(patient.getPatientId(), doctorId, items);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Could not save", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Prescription saved. The pharmacy can now dispense it.");
        dispose();
    }
}
