/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package GUIScreens;

import TimeManager.AllTimeManager;
import Appointments.Appointment;
import Appointments.AppointmentManager;
import Patient.Patient;
import Patient.PatientManager;
import Billing.BillingManager;
import Billing.Payment;
import Pharmacy.PharmacyManager;
import Pharmacy.Prescription;
import Pharmacy.PrescriptionItem;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author abdel
 */
public class ReportsPanel extends javax.swing.JPanel {

    /**
     * Creates new form ReportsPanel
     */
    private DefaultTableModel appointmentsModel;
    private DefaultTableModel treatmentModel;

    public ReportsPanel() {
        initComponents();

        yearComboBox.removeAllItems();
        for (int i = AllTimeManager.getYear(); i >= 1900; i--) {
            yearComboBox.addItem(String.valueOf(i));
        }

        monthComboBox.removeAllItems();
        monthComboBox.addItem("January");
        monthComboBox.addItem("February");
        monthComboBox.addItem("March");
        monthComboBox.addItem("April");
        monthComboBox.addItem("May");
        monthComboBox.addItem("June");
        monthComboBox.addItem("July");
        monthComboBox.addItem("August");
        monthComboBox.addItem("September");
        monthComboBox.addItem("October");
        monthComboBox.addItem("November");
        monthComboBox.addItem("December");

        dayComboBox.removeAllItems();

        for (int i = 1; i <= 31; i++) {
            if ((monthComboBox.getSelectedItem().equals("September") || monthComboBox.getSelectedItem().equals("April") || monthComboBox.getSelectedItem().equals("June") || monthComboBox.getSelectedItem().equals("November")) && i > 30) {
                break;
            } else if (monthComboBox.getSelectedItem().equals("February")) {
                int year = Integer.parseInt(String.valueOf(yearComboBox.getSelectedItem()));
                if (AllTimeManager.isLeapYear(year) && i > 29) {
                    break;
                } else if (i > 28 && !AllTimeManager.isLeapYear(year)) {
                    break;

                }
            }
            dayComboBox.addItem(String.valueOf(i));
        }
        appointmentsModel = (DefaultTableModel) appointmentsTable.getModel();
        treatmentModel = (DefaultTableModel) treatmentTable.getModel();
        treatmentModel.setColumnIdentifiers(new String[]{
            "Prescription ID", "Patient ID", "Items Dispensed", "Cost"});   // the form still says "Title 1..4"

        LocalDate today = LocalDate.now();                 // open on today's date
        yearComboBox.setSelectedItem(String.valueOf(today.getYear()));
        monthComboBox.setSelectedIndex(today.getMonthValue() - 1);
        dayComboBox.setSelectedItem(String.valueOf(today.getDayOfMonth()));
        generateReport();
    }

    private void generateReport() {
        if (dayComboBox.getSelectedItem() == null) {
            return;
        }
        int day = Integer.parseInt(dayComboBox.getSelectedItem().toString());
        int month = monthComboBox.getSelectedIndex() + 1;
        int year = Integer.parseInt(yearComboBox.getSelectedItem().toString());

        // appointments of that day
        ArrayList<Appointment> list = AppointmentManager.getByDay(day, month, year);
        list.sort(Comparator.comparingInt(Appointment::getHour).thenComparingInt(Appointment::getMinute));

        appointmentsModel.setRowCount(0);
        int completed = 0, booked = 0, cancelled = 0;
        for (Appointment a : list) {
            Patient p = PatientManager.searchById(a.getPatientID());
            appointmentsModel.addRow(new Object[]{
                String.format("%02d:%02d", a.getHour(), a.getMinute()),
                a.getAppointmentID(),
                a.getPatientID(),
                p == null ? "(deleted patient)" : p.getPatientFirstName() + " " + p.getPatientLastName(),
                a.getAppointmentDepDoctor().getDepartmentId(),
                a.getAppointmentDoctor().getDoctorId()
            });
            switch (a.getAppointmentStatus().name()) {
                case "COMPLETED":
                    completed++;
                    break;
                case "BOOKED":
                    booked++;
                    break;
                case "CANCELLED":
                    cancelled++;
                    break;
                default:
                    break;
            }
        }
        completedAppointmentsLabelCount.setText(String.valueOf(completed));
        bookedAppointmentsLabelCount.setText(String.valueOf(booked));
        cancelledAppointmentsLabelCount.setText(String.valueOf(cancelled));
        rescheduledAppointmentsLabelCount.setText("-");

        // pharmacy: prescriptions of that day that had something dispensed
        LocalDate date = LocalDate.of(year, month, day);
        treatmentModel.setRowCount(0);
        int itemsSold = 0;
        for (Prescription rx : PharmacyManager.getPrescriptions()) {
            if (!rx.getDate().equals(date)) {
                continue;
            }
            int qty = 0;
            for (PrescriptionItem item : rx.getItems()) {
                qty += item.getDispensedQty();
            }
            if (qty == 0) {
                continue;                       // pending or rejected: nothing sold
            }
            double cost = PharmacyManager.getDispensedCost(rx);
            treatmentModel.addRow(new Object[]{rx.getPrescriptionId(), rx.getPatientId(), qty, String.format("%.2f", cost)});
            itemsSold += qty;
        }
        itemsSoldLabelCount.setText(String.valueOf(itemsSold));

        // revenue = money actually received that day (same rule as the dashboard's "Revenue Today")
        double revenue = 0;
        for (Payment pay : BillingManager.getPayments()) {
            if (pay.getDate().equals(date)) {
                revenue += pay.getAmount();
            }
        }
        totalRevenueLabelCount.setText(String.format("%.2f", revenue));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        appointmentsTable = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        treatmentTable = new javax.swing.JTable();
        reportsLabel = new javax.swing.JLabel();
        dayComboBox = new javax.swing.JComboBox<>();
        monthComboBox = new javax.swing.JComboBox<>();
        yearComboBox = new javax.swing.JComboBox<>();
        dateLabe = new javax.swing.JLabel();
        slashLabel = new javax.swing.JLabel();
        slashLabel1 = new javax.swing.JLabel();
        completedAppointmentsLabel = new javax.swing.JLabel();
        completedAppointmentsLabelCount = new javax.swing.JLabel();
        bookedAppointmentsLabel = new javax.swing.JLabel();
        bookedAppointmentsLabelCount = new javax.swing.JLabel();
        rescheduledAppointmentsLabel = new javax.swing.JLabel();
        rescheduledAppointmentsLabelCount = new javax.swing.JLabel();
        cancelledAppointmentsLabel = new javax.swing.JLabel();
        cancelledAppointmentsLabelCount = new javax.swing.JLabel();
        itemsSoldLabel = new javax.swing.JLabel();
        itemsSoldLabelCount = new javax.swing.JLabel();
        totalRevenueLabel = new javax.swing.JLabel();
        totalRevenueLabelCount = new javax.swing.JLabel();
        generateReportButton = new javax.swing.JButton();

        jScrollPane1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Appointments", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Arial", 1, 18))); // NOI18N

        appointmentsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Time", "Appointment ID", "Patient ID", "Patient Name", "Doctor's Department", "Doctor's Name"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(appointmentsTable);
        if (appointmentsTable.getColumnModel().getColumnCount() > 0) {
            appointmentsTable.getColumnModel().getColumn(0).setResizable(false);
            appointmentsTable.getColumnModel().getColumn(0).setPreferredWidth(20);
            appointmentsTable.getColumnModel().getColumn(1).setResizable(false);
            appointmentsTable.getColumnModel().getColumn(1).setPreferredWidth(30);
            appointmentsTable.getColumnModel().getColumn(2).setResizable(false);
            appointmentsTable.getColumnModel().getColumn(2).setPreferredWidth(25);
            appointmentsTable.getColumnModel().getColumn(3).setResizable(false);
            appointmentsTable.getColumnModel().getColumn(3).setPreferredWidth(33);
            appointmentsTable.getColumnModel().getColumn(4).setResizable(false);
            appointmentsTable.getColumnModel().getColumn(5).setResizable(false);
            appointmentsTable.getColumnModel().getColumn(5).setPreferredWidth(33);
        }

        jScrollPane2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Treatment", javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Arial", 1, 18))); // NOI18N

        treatmentTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(treatmentTable);

        reportsLabel.setFont(new java.awt.Font("Serif", 1, 36)); // NOI18N
        reportsLabel.setText("Reports");

        dayComboBox.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        dayComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        dayComboBox.addActionListener(this::dayComboBoxActionPerformed);

        monthComboBox.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        monthComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        monthComboBox.addActionListener(this::monthComboBoxActionPerformed);

        yearComboBox.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        yearComboBox.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        yearComboBox.addActionListener(this::yearComboBoxActionPerformed);

        dateLabe.setFont(new java.awt.Font("Arial", 1, 24)); // NOI18N
        dateLabe.setText("Date:");

        slashLabel.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        slashLabel.setText("/");

        slashLabel1.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        slashLabel1.setText("/");

        completedAppointmentsLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        completedAppointmentsLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        completedAppointmentsLabel.setText("Completed :");

        completedAppointmentsLabelCount.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        completedAppointmentsLabelCount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        completedAppointmentsLabelCount.setText("jLabel2");

        bookedAppointmentsLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        bookedAppointmentsLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        bookedAppointmentsLabel.setText("Booked:");

        bookedAppointmentsLabelCount.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        bookedAppointmentsLabelCount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        bookedAppointmentsLabelCount.setText("jLabel4");

        rescheduledAppointmentsLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        rescheduledAppointmentsLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        rescheduledAppointmentsLabel.setText("Rescheduled:");

        rescheduledAppointmentsLabelCount.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        rescheduledAppointmentsLabelCount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        rescheduledAppointmentsLabelCount.setText("jLabel6");

        cancelledAppointmentsLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        cancelledAppointmentsLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cancelledAppointmentsLabel.setText("Cancelled:");

        cancelledAppointmentsLabelCount.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        cancelledAppointmentsLabelCount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        cancelledAppointmentsLabelCount.setText("jLabel8");

        itemsSoldLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        itemsSoldLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        itemsSoldLabel.setText("Items Sold:");

        itemsSoldLabelCount.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        itemsSoldLabelCount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        itemsSoldLabelCount.setText("jLabel2");

        totalRevenueLabel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        totalRevenueLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalRevenueLabel.setText("Total Revenue:");

        totalRevenueLabelCount.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        totalRevenueLabelCount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalRevenueLabelCount.setText("jLabel4");

        generateReportButton.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        generateReportButton.setText("Generate Report");
        generateReportButton.addActionListener(this::generateReportButtonActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(completedAppointmentsLabel)
                        .addGap(75, 75, 75)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(bookedAppointmentsLabel)
                            .addComponent(bookedAppointmentsLabelCount, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 602, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(itemsSoldLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(itemsSoldLabelCount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(totalRevenueLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(totalRevenueLabelCount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(107, 107, 107))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 568, Short.MAX_VALUE)
                        .addContainerGap())))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(completedAppointmentsLabelCount, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(273, 273, 273)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(rescheduledAppointmentsLabel)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(dateLabe)
                                        .addGap(18, 18, 18)
                                        .addComponent(dayComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(rescheduledAppointmentsLabelCount, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addComponent(slashLabel)
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(monthComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(slashLabel1)
                                        .addGap(18, 18, 18)
                                        .addComponent(yearComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(cancelledAppointmentsLabel)
                                    .addComponent(cancelledAppointmentsLabelCount, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(reportsLabel)
                                .addGap(157, 157, 157)))
                        .addGap(125, 125, 125)
                        .addComponent(generateReportButton)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(reportsLabel)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(monthComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(yearComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dayComboBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dateLabe)
                    .addComponent(slashLabel)
                    .addComponent(slashLabel1)
                    .addComponent(generateReportButton, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(bookedAppointmentsLabel)
                    .addComponent(rescheduledAppointmentsLabel)
                    .addComponent(cancelledAppointmentsLabel)
                    .addComponent(itemsSoldLabel)
                    .addComponent(totalRevenueLabel)
                    .addComponent(completedAppointmentsLabel))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(completedAppointmentsLabelCount)
                    .addComponent(bookedAppointmentsLabelCount)
                    .addComponent(rescheduledAppointmentsLabelCount)
                    .addComponent(cancelledAppointmentsLabelCount)
                    .addComponent(itemsSoldLabelCount)
                    .addComponent(totalRevenueLabelCount))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 17, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2)
                    .addComponent(jScrollPane1))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void dayComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_dayComboBoxActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_dayComboBoxActionPerformed

    private void monthComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_monthComboBoxActionPerformed
        // TODO add your handling code here:

        updateDays();
    }//GEN-LAST:event_monthComboBoxActionPerformed

    private void yearComboBoxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_yearComboBoxActionPerformed
        // TODO add your handling code here:

        updateDays();
    }//GEN-LAST:event_yearComboBoxActionPerformed

    private void generateReportButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_generateReportButtonActionPerformed
        // TODO add your handling code here:
        generateReport();

    }//GEN-LAST:event_generateReportButtonActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable appointmentsTable;
    private javax.swing.JLabel bookedAppointmentsLabel;
    private javax.swing.JLabel bookedAppointmentsLabelCount;
    private javax.swing.JLabel cancelledAppointmentsLabel;
    private javax.swing.JLabel cancelledAppointmentsLabelCount;
    private javax.swing.JLabel completedAppointmentsLabel;
    private javax.swing.JLabel completedAppointmentsLabelCount;
    private javax.swing.JLabel dateLabe;
    private javax.swing.JComboBox<String> dayComboBox;
    private javax.swing.JButton generateReportButton;
    private javax.swing.JLabel itemsSoldLabel;
    private javax.swing.JLabel itemsSoldLabelCount;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JComboBox<String> monthComboBox;
    private javax.swing.JLabel reportsLabel;
    private javax.swing.JLabel rescheduledAppointmentsLabel;
    private javax.swing.JLabel rescheduledAppointmentsLabelCount;
    private javax.swing.JLabel slashLabel;
    private javax.swing.JLabel slashLabel1;
    private javax.swing.JLabel totalRevenueLabel;
    private javax.swing.JLabel totalRevenueLabelCount;
    private javax.swing.JTable treatmentTable;
    private javax.swing.JComboBox<String> yearComboBox;
    // End of variables declaration//GEN-END:variables

    private void updateDays() {

        if (monthComboBox.getSelectedItem() == null) {
            return;
        }
        int oldDay = dayComboBox.getSelectedIndex();
        dayComboBox.removeAllItems();

        for (int i = 1; i <= 31; i++) {
            if ((monthComboBox.getSelectedItem().equals("September") || monthComboBox.getSelectedItem().equals("April") || monthComboBox.getSelectedItem().equals("June") || monthComboBox.getSelectedItem().equals("November")) && i > 30) {
                break;
            } else if (monthComboBox.getSelectedItem().equals("February")) {
                int year = Integer.parseInt(String.valueOf(yearComboBox.getSelectedItem()));
                if (year % 4 == 0 && i > 29) {
                    break;
                } else if (i > 28 && year % 4 != 0) {
                    break;

                }
            }
            dayComboBox.addItem(String.valueOf(i));
        }

        if (oldDay >= 0) {
            dayComboBox.setSelectedIndex(Math.min(oldDay, dayComboBox.getItemCount() - 1));
        }

    }
}
