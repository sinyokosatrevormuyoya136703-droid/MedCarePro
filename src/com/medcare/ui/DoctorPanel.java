package com.medcare.ui;

import com.medcare.dao.DoctorDAO;
import com.medcare.model.Doctor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DoctorPanel extends JPanel {

    private final DoctorDAO doctorDAO;
    private final JTable table;
    private final DefaultTableModel tableModel;

    public DoctorPanel() {
        this.doctorDAO = new DoctorDAO();
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(new Color(248, 250, 252));

        // Top Toolbar
        JPanel topBar = new JPanel(new BorderLayout(10, 10));
        topBar.setOpaque(false);

        JLabel heading = new JLabel("Doctors Directory");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(15, 23, 42));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JButton addBtn = new JButton("+ Add Doctor");
        addBtn.setBackground(new Color(37, 99, 235));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(e -> showAddEditDialog(null));

        JButton editBtn = new JButton("Edit");
        editBtn.addActionListener(e -> editSelectedDoctor());

        JButton toggleStatusBtn = new JButton("Toggle Status");
        toggleStatusBtn.addActionListener(e -> toggleDoctorStatus());

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setForeground(new Color(220, 38, 38));
        deleteBtn.addActionListener(e -> deleteSelectedDoctor());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadDoctorData());

        actionPanel.add(addBtn);
        actionPanel.add(editBtn);
        actionPanel.add(toggleStatusBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(refreshBtn);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(actionPanel, BorderLayout.EAST);

        // Table Setup
        String[] columns = {"ID", "Doctor Name", "Specialization", "Qualification", "Phone", "Email", "Fee (₹)", "Days", "Status"};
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
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                c.setHorizontalAlignment(SwingConstants.CENTER);
                String status = String.valueOf(value);
                if ("AVAILABLE".equalsIgnoreCase(status)) {
                    c.setForeground(new Color(22, 163, 74));
                    c.setText("● Available");
                } else {
                    c.setForeground(new Color(220, 38, 38));
                    c.setText("○ On Leave");
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadDoctorData();
    }

    public void loadDoctorData() {
        tableModel.setRowCount(0);
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        for (Doctor d : doctors) {
            tableModel.addRow(new Object[]{
                    d.getId(),
                    d.getName(),
                    d.getSpecialization(),
                    d.getQualification(),
                    d.getPhone(),
                    d.getEmail(),
                    String.format("%.2f", d.getConsultationFee()),
                    d.getAvailableDays(),
                    d.getStatus()
            });
        }
    }

    private void editSelectedDoctor() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        Doctor d = doctorDAO.getDoctorById(id);
        if (d != null) {
            showAddEditDialog(d);
        }
    }

    private void toggleDoctorStatus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to toggle status.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        Doctor d = doctorDAO.getDoctorById(id);
        if (d != null) {
            String newStatus = "AVAILABLE".equalsIgnoreCase(d.getStatus()) ? "ON_LEAVE" : "AVAILABLE";
            d.setStatus(newStatus);
            doctorDAO.updateDoctor(d);
            loadDoctorData();
        }
    }

    private void deleteSelectedDoctor() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete " + name + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            doctorDAO.deleteDoctor(id);
            loadDoctorData();
        }
    }

    private void showAddEditDialog(Doctor existing) {
        boolean isEdit = (existing != null);
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isEdit ? "Edit Doctor" : "Add New Doctor", true);
        dialog.setSize(440, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridLayout(9, 2, 8, 10));
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JTextField nameF = new JTextField(isEdit ? existing.getName() : "Dr. ");
        JTextField specF = new JTextField(isEdit ? existing.getSpecialization() : "General Physician");
        JTextField qualF = new JTextField(isEdit ? existing.getQualification() : "MBBS, MD");
        JTextField phoneF = new JTextField(isEdit ? existing.getPhone() : "");
        JTextField emailF = new JTextField(isEdit ? existing.getEmail() : "");
        JTextField feeF = new JTextField(isEdit ? String.valueOf(existing.getConsultationFee()) : "500.0");
        JTextField daysF = new JTextField(isEdit ? existing.getAvailableDays() : "Mon-Sat");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"AVAILABLE", "ON_LEAVE"});
        if (isEdit) statusBox.setSelectedItem(existing.getStatus());

        panel.add(new JLabel("Full Name *:")); panel.add(nameF);
        panel.add(new JLabel("Specialization *:")); panel.add(specF);
        panel.add(new JLabel("Qualification:")); panel.add(qualF);
        panel.add(new JLabel("Phone:")); panel.add(phoneF);
        panel.add(new JLabel("Email:")); panel.add(emailF);
        panel.add(new JLabel("Consultation Fee (₹) *:")); panel.add(feeF);
        panel.add(new JLabel("Available Days:")); panel.add(daysF);
        panel.add(new JLabel("Status:")); panel.add(statusBox);

        JButton saveBtn = new JButton(isEdit ? "Update Doctor" : "Register Doctor");
        saveBtn.setBackground(new Color(37, 99, 235));
        saveBtn.setForeground(Color.WHITE);

        saveBtn.addActionListener(e -> {
            String name = nameF.getText().trim();
            String spec = specF.getText().trim();
            String feeStr = feeF.getText().trim();

            if (name.isEmpty() || spec.isEmpty() || feeStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name, Specialization, and Fee are required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double fee;
            try {
                fee = Double.parseDouble(feeStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid numeric fee.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (isEdit) {
                existing.setName(name);
                existing.setSpecialization(spec);
                existing.setQualification(qualF.getText().trim());
                existing.setPhone(phoneF.getText().trim());
                existing.setEmail(emailF.getText().trim());
                existing.setConsultationFee(fee);
                existing.setAvailableDays(daysF.getText().trim());
                existing.setStatus((String) statusBox.getSelectedItem());

                if (doctorDAO.updateDoctor(existing)) {
                    JOptionPane.showMessageDialog(dialog, "Doctor updated successfully.");
                    dialog.dispose();
                    loadDoctorData();
                }
            } else {
                Doctor d = new Doctor(0, name, spec, qualF.getText().trim(), phoneF.getText().trim(),
                        emailF.getText().trim(), fee, daysF.getText().trim(), (String) statusBox.getSelectedItem());
                if (doctorDAO.addDoctor(d)) {
                    JOptionPane.showMessageDialog(dialog, "Doctor registered successfully with ID: " + d.getId());
                    dialog.dispose();
                    loadDoctorData();
                }
            }
        });

        panel.add(new JLabel(""));
        panel.add(saveBtn);

        dialog.add(panel);
        dialog.setVisible(true);
    }
}
