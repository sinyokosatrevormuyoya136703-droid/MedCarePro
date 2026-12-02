package com.medcare.ui;

import com.medcare.dao.AppointmentDAO;
import com.medcare.dao.BillDAO;
import com.medcare.dao.PatientDAO;
import com.medcare.model.Appointment;
import com.medcare.model.Bill;
import com.medcare.model.Patient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class BillingPanel extends JPanel {

    private final BillDAO billDAO;
    private final PatientDAO patientDAO;
    private final AppointmentDAO appointmentDAO;
    private final JTable table;
    private final DefaultTableModel tableModel;

    public BillingPanel() {
        this.billDAO = new BillDAO();
        this.patientDAO = new PatientDAO();
        this.appointmentDAO = new AppointmentDAO();

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(new Color(248, 250, 252));

        // Top Toolbar
        JPanel topBar = new JPanel(new BorderLayout(10, 10));
        topBar.setOpaque(false);

        JLabel heading = new JLabel("Billing & Invoices");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(15, 23, 42));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JButton createBillBtn = new JButton("+ Generate Invoice");
        createBillBtn.setBackground(new Color(37, 99, 235));
        createBillBtn.setForeground(Color.WHITE);
        createBillBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        createBillBtn.setFocusPainted(false);
        createBillBtn.addActionListener(e -> showCreateBillDialog());

        JButton viewInvoiceBtn = new JButton("Print / View Invoice");
        viewInvoiceBtn.addActionListener(e -> viewSelectedInvoice());

        JButton markPaidBtn = new JButton("Mark as Paid");
        markPaidBtn.addActionListener(e -> markAsPaid());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadBills());

        actionPanel.add(createBillBtn);
        actionPanel.add(viewInvoiceBtn);
        actionPanel.add(markPaidBtn);
        actionPanel.add(refreshBtn);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(actionPanel, BorderLayout.EAST);

        // Table Setup
        String[] columns = {"Bill ID", "Patient Name", "Consultation (₹)", "Treatment (₹)", "Medicine (₹)", "Discount (₹)", "Total (₹)", "Mode", "Status", "Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(7).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(7).setPreferredWidth(70);

        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                c.setHorizontalAlignment(SwingConstants.CENTER);
                String st = String.valueOf(value);
                if ("PAID".equalsIgnoreCase(st)) {
                    c.setForeground(new Color(22, 163, 74));
                    c.setText("● PAID");
                } else {
                    c.setForeground(new Color(220, 38, 38));
                    c.setText("○ PENDING");
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadBills();
    }

    public void loadBills() {
        tableModel.setRowCount(0);
        List<Bill> bills = billDAO.getAllBills();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (Bill b : bills) {
            tableModel.addRow(new Object[]{
                    b.getId(),
                    b.getPatientName(),
                    String.format("%.2f", b.getConsultationFee()),
                    String.format("%.2f", b.getTreatmentCharges()),
                    String.format("%.2f", b.getMedicineCharges()),
                    String.format("%.2f", b.getDiscount()),
                    String.format("%.2f", b.getTotalAmount()),
                    b.getPaymentMode(),
                    b.getPaymentStatus(),
                    b.getBillDate() != null ? sdf.format(b.getBillDate()) : "N/A"
            });
        }
    }

    private void markAsPaid() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an invoice first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int billId = (int) tableModel.getValueAt(row, 0);
        if (billDAO.updatePaymentStatus(billId, "PAID")) {
            JOptionPane.showMessageDialog(this, "Bill ID #" + billId + " marked as PAID.", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadBills();
        }
    }

    private void viewSelectedInvoice() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an invoice from the table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int billId = (int) tableModel.getValueAt(row, 0);
        Bill bill = billDAO.getBillById(billId);
        if (bill == null) return;

        Patient patient = patientDAO.getPatientById(bill.getPatientId());

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Invoice #" + bill.getId(), true);
        dialog.setSize(480, 560);
        dialog.setLocationRelativeTo(this);

        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setMargin(new Insets(15, 20, 15, 20));

        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("             MEDCARE PRO HEALTHCARE\n");
        sb.append("         Official Tax Invoice & Receipt\n");
        sb.append("====================================================\n");
        sb.append(String.format("Invoice No:   #INV-%05d\n", bill.getId()));
        sb.append(String.format("Date:         %s\n", bill.getBillDate() != null ? bill.getBillDate().toString() : "Current"));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("Patient ID:   %d\n", bill.getPatientId()));
        sb.append(String.format("Patient Name: %s\n", bill.getPatientName()));
        if (patient != null) {
            sb.append(String.format("Contact:      %s  | Blood Group: %s\n", patient.getPhone(), patient.getBloodGroup()));
        }
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-30s %15s\n", "Description", "Amount (INR)"));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-30s %15.2f\n", "Doctor Consultation Fee", bill.getConsultationFee()));
        sb.append(String.format("%-30s %15.2f\n", "Procedures & Treatment", bill.getTreatmentCharges()));
        sb.append(String.format("%-30s %15.2f\n", "Pharmacy / Medications", bill.getMedicineCharges()));
        sb.append("----------------------------------------------------\n");
        double subtotal = bill.getConsultationFee() + bill.getTreatmentCharges() + bill.getMedicineCharges();
        sb.append(String.format("%-30s %15.2f\n", "Subtotal:", subtotal));
        sb.append(String.format("%-30s %15.2f\n", "Special Discount:", bill.getDiscount()));
        sb.append("====================================================\n");
        sb.append(String.format("%-30s %15.2f\n", "NET PAYABLE TOTAL:", bill.getTotalAmount()));
        sb.append("====================================================\n");
        sb.append(String.format("Payment Mode:    %s\n", bill.getPaymentMode()));
        sb.append(String.format("Payment Status:  %s\n", bill.getPaymentStatus()));
        sb.append("\n          Thank you for choosing MedCare Pro!\n");
        sb.append("             Wish you a speedy recovery!\n");
        sb.append("====================================================\n");

        area.setText(sb.toString());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton printBtn = new JButton("🖨️ Print Receipt");
        printBtn.addActionListener(e -> {
            try {
                boolean complete = area.print();
                if (complete) {
                    JOptionPane.showMessageDialog(dialog, "Printing completed successfully.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Print failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());

        bottomPanel.add(printBtn);
        bottomPanel.add(closeBtn);

        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showCreateBillDialog() {
        List<Patient> patients = patientDAO.getAllPatients();
        if (patients.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No patients found. Please add a patient first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Generate Patient Bill", true);
        dialog.setSize(440, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridLayout(8, 2, 8, 10));
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JComboBox<Patient> patCombo = new JComboBox<>(patients.toArray(new Patient[0]));
        JTextField consultField = new JTextField("500.0");
        JTextField treatField = new JTextField("0.0");
        JTextField medField = new JTextField("250.0");
        JTextField discField = new JTextField("0.0");
        JLabel totalLabel = new JLabel("₹ 750.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        totalLabel.setForeground(new Color(37, 99, 235));

        JComboBox<String> modeCombo = new JComboBox<>(new String[]{"CASH", "CARD", "UPI"});
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"PAID", "PENDING"});

        Runnable recalc = () -> {
            try {
                double c = Double.parseDouble(consultField.getText().trim());
                double t = Double.parseDouble(treatField.getText().trim());
                double m = Double.parseDouble(medField.getText().trim());
                double d = Double.parseDouble(discField.getText().trim());
                double net = Math.max(0, (c + t + m) - d);
                totalLabel.setText(String.format("₹ %.2f", net));
            } catch (Exception ignored) {}
        };

        consultField.addKeyListener(new java.awt.event.KeyAdapter() { public void keyReleased(java.awt.event.KeyEvent e) { recalc.run(); } });
        treatField.addKeyListener(new java.awt.event.KeyAdapter() { public void keyReleased(java.awt.event.KeyEvent e) { recalc.run(); } });
        medField.addKeyListener(new java.awt.event.KeyAdapter() { public void keyReleased(java.awt.event.KeyEvent e) { recalc.run(); } });
        discField.addKeyListener(new java.awt.event.KeyAdapter() { public void keyReleased(java.awt.event.KeyEvent e) { recalc.run(); } });

        panel.add(new JLabel("Select Patient *:")); panel.add(patCombo);
        panel.add(new JLabel("Consultation Fee (₹):")); panel.add(consultField);
        panel.add(new JLabel("Treatment Charges (₹):")); panel.add(treatField);
        panel.add(new JLabel("Pharmacy Charges (₹):")); panel.add(medField);
        panel.add(new JLabel("Discount (₹):")); panel.add(discField);
        panel.add(new JLabel("Calculated Total:")); panel.add(totalLabel);
        panel.add(new JLabel("Payment Mode:")); panel.add(modeCombo);
        panel.add(new JLabel("Payment Status:")); panel.add(statusCombo);

        JButton saveBtn = new JButton("Generate & Save Bill");
        saveBtn.setBackground(new Color(37, 99, 235));
        saveBtn.setForeground(Color.WHITE);

        saveBtn.addActionListener(e -> {
            Patient p = (Patient) patCombo.getSelectedItem();
            if (p == null) return;

            try {
                double c = Double.parseDouble(consultField.getText().trim());
                double t = Double.parseDouble(treatField.getText().trim());
                double m = Double.parseDouble(medField.getText().trim());
                double d = Double.parseDouble(discField.getText().trim());
                double net = Math.max(0, (c + t + m) - d);

                Bill bill = new Bill(0, p.getId(), 0, c, t, m, d, net,
                        (String) statusCombo.getSelectedItem(), (String) modeCombo.getSelectedItem());

                if (billDAO.generateBill(bill)) {
                    JOptionPane.showMessageDialog(dialog, "Invoice #" + bill.getId() + " generated successfully!");
                    dialog.dispose();
                    loadBills();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to create invoice in database.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers for charges.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(panel, BorderLayout.CENTER);
        JPanel bWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bWrap.setBorder(new EmptyBorder(0, 0, 15, 0));
        bWrap.add(saveBtn);
        wrap.add(bWrap, BorderLayout.SOUTH);

        dialog.add(wrap);
        dialog.setVisible(true);
    }
}
