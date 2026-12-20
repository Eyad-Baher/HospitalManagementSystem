package TestTools;

import GUIScreens.MainFrame;
import Patient.PatientFileManager;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * TEST ONLY. Run THIS class (not HospitalManagement) to test the dashboard.
 * It opens your real main window plus a small control window with buttons.
 * Nothing is saved to the csv files when the program closes.
 */
public class DashboardTester extends JFrame {

    private final JLabel expectedLabel = new JLabel();

    public DashboardTester() {
        setTitle("Dashboard Tester");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setAlwaysOnTop(true);

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        addButton(panel, "1. Load full sample data", true, () -> {
            DashboardTestData.loadSample();
            return true;
        });
        addButton(panel, "Fire an activity event", false, () -> {
            DashboardTestData.fireEvent();
            return true;
        });
        addButton(panel, "Book appointment TODAY", true,
                () -> DashboardTestData.book(LocalDate.now()) != null);
        addButton(panel, "Book appointment TOMORROW (must NOT show)", true,
                () -> DashboardTestData.book(LocalDate.now().plusDays(1)) != null);
        addButton(panel, "Advance next appointment one step", false, DashboardTestData::advanceOne);
        addButton(panel, "Cancel next booked appointment", false, DashboardTestData::cancelOne);
        addButton(panel, "Check a patient into the waiting queue", true, DashboardTestData::addToQueue);
        addButton(panel, "Call next from the queue", false, DashboardTestData::callNext);
        addButton(panel, "Pharmacy sale TODAY", false, () -> {
            DashboardTestData.sale(LocalDate.now());
            return true;
        });
        addButton(panel, "Pharmacy sale YESTERDAY (must NOT count)", false, () -> {
            DashboardTestData.sale(LocalDate.now().minusDays(1));
            return true;
        });
        addButton(panel, "Reset test data", false, () -> {
            DashboardTestData.resetAll();
            return true;
        });

        JPanel bottom = new JPanel(new GridLayout(0, 1));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        bottom.add(new JLabel("What the dashboard SHOULD show:"));
        bottom.add(expectedLabel);

        getContentPane().add(panel, java.awt.BorderLayout.CENTER);
        getContentPane().add(bottom, java.awt.BorderLayout.SOUTH);
        updateExpected();
        pack();

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation(Math.max(0, screen.width - getWidth() - 20), 40);
    }

    private interface Action {
        boolean run();
    }

    private void addButton(JPanel panel, String text, boolean needsPatients, Action action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> {
            if (needsPatients && !DashboardTestData.hasPatients()) {
                JOptionPane.showMessageDialog(this,
                        "No patients loaded. Put Patients/PatientsData.csv in the program's folder and restart.");
                return;
            }
            try {
                if (!action.run()) {
                    JOptionPane.showMessageDialog(this, "Nothing to do for that button right now.");
                }
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Test action failed: " + ex);
                ex.printStackTrace();
            }
            updateExpected();
        });
        panel.add(b);
    }

    private void updateExpected() {
        expectedLabel.setText("<html>" + DashboardTestData.expectedSummary().replace("   |   ", "<br>") + "</html>");
        pack();
    }

    public static void main(String[] args) {
        PatientFileManager.loadPatientDetails();      // same as the real main, but NO shutdown hook
        EventQueue.invokeLater(() -> {
            new MainFrame().setVisible(true);
            new DashboardTester().setVisible(true);
        });
    }
}