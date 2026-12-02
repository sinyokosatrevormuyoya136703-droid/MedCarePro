package com.medcare.ui;

import com.medcare.dao.AppointmentDAO;
import com.medcare.dao.BillDAO;
import com.medcare.dao.DoctorDAO;
import com.medcare.dao.PatientDAO;
import com.medcare.model.Bill;
import com.medcare.model.Patient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

public class ReportsPanel extends JPanel {

    private final PatientDAO patientDAO;
    private final DoctorDAO doctorDAO;
    private final AppointmentDAO appointmentDAO;
    private final BillDAO billDAO;

    private JLabel patCountLabel;
    private JLabel docCountLabel;
    private JLabel appCountLabel;
    private JLabel revLabel;

    public ReportsPanel() {
        this.patientDAO = new PatientDAO();
        this.doctorDAO = new DoctorDAO();
        this.appointmentDAO = new AppointmentDAO();
        this.billDAO = new BillDAO();

        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));
        setBackground(new Color(248, 250, 252));

        // Header
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel heading = new JLabel("Executive Analytics & Hospital Reports");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(15, 23, 42));

        JButton refreshBtn = new JButton("Refresh Metrics");
        refreshBtn.addActionListener(e -> refreshMetrics());
        topBar.add(heading, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Center: Cards + Export Actions
        JPanel centerPanel = new JPanel(new BorderLayout(20, 25));
        centerPanel.setOpaque(false);

        // 4 KPI Cards
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 15, 0));
        cardsGrid.setOpaque(false);

        patCountLabel = new JLabel("0", SwingConstants.CENTER);
        docCountLabel = new JLabel("0", SwingConstants.CENTER);
        appCountLabel = new JLabel("0", SwingConstants.CENTER);
        revLabel = new JLabel("₹ 0.00", SwingConstants.CENTER);

        cardsGrid.add(createMetricCard("Total Patients", patCountLabel, new Color(37, 99, 235)));
        cardsGrid.add(createMetricCard("Available Doctors", docCountLabel, new Color(13, 148, 136)));
        cardsGrid.add(createMetricCard("Pending Appointments", appCountLabel, new Color(217, 119, 6)));
        cardsGrid.add(createMetricCard("Total Revenue", revLabel, new Color(22, 163, 74)));

        // Middle Section: Project & Architecture Info Box (Super helpful for Viva/Presentation!)
        JPanel infoPanel = new JPanel(new BorderLayout(15, 15));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel infoTitle = new JLabel("Academic Presentation & Evaluation Notes");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        infoTitle.setForeground(new Color(30, 41, 59));

        JTextArea infoText = new JTextArea();
        infoText.setEditable(false);
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoText.setOpaque(false);
        infoText.setText(
                "• Course: Advanced Java Technology (AJT) Mini Project\n" +
                "• Technologies Used: Java Swing (Modern FlatLaf GUI), JDBC Architecture (DriverManager, Connection, PreparedStatement, ResultSet)\n" +
                "• Database Layer: Zero-configuration embedded SQLite (local medcare.db) with seamless MySQL Server interoperability\n" +
                "• Architecture Pattern: Model-View-DAO (Data Access Object) layered architecture with separation of concerns\n" +
                "• Security & Integrity: Parameterized SQL queries preventing SQL Injection attacks, Foreign Keys with cascading actions\n" +
                "• Core Features: Authentication & Roles, Patient CRUD, Doctor Scheduling, Appointment Management, Automated Billing & Invoice Printing"
        );

        infoPanel.add(infoTitle, BorderLayout.NORTH);
        infoPanel.add(infoText, BorderLayout.CENTER);

        // Bottom Exports Bar
        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        exportPanel.setOpaque(false);

        JLabel expLabel = new JLabel("Export Database Reports:");
        expLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton expPatBtn = new JButton("Export Patients CSV");
        expPatBtn.addActionListener(e -> exportPatients());

        JButton expBillsBtn = new JButton("Export Financial Bills CSV");
        expBillsBtn.addActionListener(e -> exportBills());

        exportPanel.add(expLabel);
        exportPanel.add(expPatBtn);
        exportPanel.add(expBillsBtn);

        centerPanel.add(cardsGrid, BorderLayout.NORTH);
        centerPanel.add(infoPanel, BorderLayout.CENTER);
        centerPanel.add(exportPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        refreshMetrics();
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accentColor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240)),
                        new EmptyBorder(15, 15, 15, 15)
                )
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLbl.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(new Color(15, 23, 42));

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshMetrics() {
        int patCount = patientDAO.getTotalPatientsCount();
        int docCount = doctorDAO.getTotalDoctorsCount();
        int appCount = appointmentDAO.getScheduledAppointmentsCount();
        double rev = billDAO.getTotalRevenue();

        patCountLabel.setText(String.valueOf(patCount));
        docCountLabel.setText(String.valueOf(docCount));
        appCountLabel.setText(String.valueOf(appCount));
        revLabel.setText(String.format("₹ %.2f", rev));
    }

    private void exportPatients() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("patients_master.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(new FileWriter(target))) {
                writer.println("ID,Name,Age,Gender,Phone,Blood Group,Address,Medical History");
                for (Patient p : patientDAO.getAllPatients()) {
                    writer.printf("%d,\"%s\",%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                            p.getId(), p.getName(), p.getAge(), p.getGender(),
                            p.getPhone(), p.getBloodGroup(), p.getAddress(), p.getMedicalHistory());
                }
                JOptionPane.showMessageDialog(this, "Exported successfully to:\n" + target.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportBills() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("financial_bills.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(new FileWriter(target))) {
                writer.println("Bill ID,Patient Name,Consultation,Treatment,Medicine,Discount,Total,Mode,Status,Date");
                for (Bill b : billDAO.getAllBills()) {
                    writer.printf("%d,\"%s\",%.2f,%.2f,%.2f,%.2f,%.2f,\"%s\",\"%s\",\"%s\"%n",
                            b.getId(), b.getPatientName(), b.getConsultationFee(), b.getTreatmentCharges(),
                            b.getMedicineCharges(), b.getDiscount(), b.getTotalAmount(),
                            b.getPaymentMode(), b.getPaymentStatus(),
                            b.getBillDate() != null ? b.getBillDate().toString() : "");
                }
                JOptionPane.showMessageDialog(this, "Exported successfully to:\n" + target.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
