package com.medcare.ui;

import com.medcare.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainDashboard extends JFrame {

    private final User currentUser;
    private final PatientPanel patientPanel;
    private final DoctorPanel doctorPanel;
    private final AppointmentPanel appointmentPanel;
    private final BillingPanel billingPanel;
    private final ReportsPanel reportsPanel;

    public MainDashboard(User user) {
        super("MedCare Pro - Hospital Management System | Dashboard");
        this.currentUser = user;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(248, 250, 252));

        // 1. Top Header Bar
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(Color.WHITE);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                new EmptyBorder(12, 25, 12, 25)
        ));

        // Left Branding
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);

        JLabel brandIcon = new JLabel("+", SwingConstants.CENTER);
        brandIcon.setFont(new Font("Segoe UI", Font.BOLD, 26));
        brandIcon.setForeground(Color.WHITE);
        brandIcon.setOpaque(true);
        brandIcon.setBackground(new Color(37, 99, 235));
        brandIcon.setPreferredSize(new Dimension(38, 38));

        JPanel titleWrap = new JPanel(new GridLayout(2, 1, 0, 0));
        titleWrap.setOpaque(false);
        JLabel titleLbl = new JLabel("MedCare Pro");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLbl.setForeground(new Color(15, 23, 42));

        JLabel subLbl = new JLabel("Smart Healthcare Information System");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(new Color(100, 116, 139));

        titleWrap.add(titleLbl);
        titleWrap.add(subLbl);
        brandPanel.add(brandIcon);
        brandPanel.add(titleWrap);

        // Right Info & Logout
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userPanel.setOpaque(false);

        String today = new SimpleDateFormat("EEE, dd MMM yyyy").format(new Date());
        JLabel dateLbl = new JLabel(today);
        dateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLbl.setForeground(new Color(100, 116, 139));

        JLabel userBadge = new JLabel(currentUser.getFullName() + " [" + currentUser.getRole() + "]");
        userBadge.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userBadge.setForeground(new Color(30, 41, 59));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        logoutBtn.setBackground(new Color(241, 245, 249));
        logoutBtn.setForeground(new Color(71, 85, 105));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            }
        });

        userPanel.add(dateLbl);
        userPanel.add(userBadge);
        userPanel.add(logoutBtn);

        headerBar.add(brandPanel, BorderLayout.WEST);
        headerBar.add(userPanel, BorderLayout.EAST);

        // 2. Central Navigation & Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        patientPanel = new PatientPanel();
        doctorPanel = new DoctorPanel();
        appointmentPanel = new AppointmentPanel();
        billingPanel = new BillingPanel();
        reportsPanel = new ReportsPanel();

        tabbedPane.addTab("Patients", patientPanel);
        tabbedPane.addTab("Doctors", doctorPanel);
        tabbedPane.addTab("Appointments", appointmentPanel);
        tabbedPane.addTab("Billing & Invoices", billingPanel);
        tabbedPane.addTab("Reports & Analytics", reportsPanel);

        // Tab change listener to auto-refresh data
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            switch (idx) {
                case 0 -> patientPanel.loadPatientData();
                case 1 -> doctorPanel.loadDoctorData();
                case 2 -> appointmentPanel.loadAppointments();
                case 3 -> billingPanel.loadBills();
                case 4 -> reportsPanel.refreshMetrics();
            }
        });

        root.add(headerBar, BorderLayout.NORTH);
        root.add(tabbedPane, BorderLayout.CENTER);

        add(root);
    }
}
