package com.medcare.ui;

import com.medcare.dao.PatientDAO;
import com.medcare.model.Patient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

public class PatientPanel extends JPanel {

    private final PatientDAO patientDAO;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JTextField searchField;

    public PatientPanel() {
        this.patientDAO = new PatientDAO();
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(new Color(248, 250, 252));

        // Top Toolbar
        JPanel topBar = new JPanel(new BorderLayout(10, 10));
        topBar.setOpaque(false);

        JLabel heading = new JLabel("Patients Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(15, 23, 42));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        searchField = new JTextField(15);
        searchField.putClientProperty("JTextField.placeholderText", "Search name or phone...");
        searchField.setPreferredSize(new Dimension(200, 34));

        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> performSearch());

        JButton addBtn = new JButton("+ Add Patient");
        addBtn.setBackground(new Color(37, 99, 235));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(e -> showAddEditDialog(null));

        JButton editBtn = new JButton("Edit");
        editBtn.addActionListener(e -> editSelectedPatient());

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setForeground(new Color(220, 38, 38));
        deleteBtn.addActionListener(e -> deleteSelectedPatient());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadPatientData());

        JButton exportBtn = new JButton("Export CSV");
        exportBtn.addActionListener(e -> exportToCSV());

        actionPanel.add(searchField);
        actionPanel.add(searchBtn);
        actionPanel.add(addBtn);
        actionPanel.add(editBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(refreshBtn);
        actionPanel.add(exportBtn);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(actionPanel, BorderLayout.EAST);

        // Table Setup
        String[] columns = {"ID", "Full Name", "Age", "Gender", "Phone", "Blood Group", "Address", "Medical History"};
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

        // Center align ID, Age, Gender, Blood Group
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setPreferredWidth(60);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadPatientData();
    }

    public void loadPatientData() {
        tableModel.setRowCount(0);
        List<Patient> patients = patientDAO.getAllPatients();
        for (Patient p : patients) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getAge(),
                    p.getGender(),
                    p.getPhone(),
                    p.getBloodGroup(),
                    p.getAddress(),
                    p.getMedicalHistory()
            });
        }
    }

    private void performSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadPatientData();
            return;
        }
        tableModel.setRowCount(0);
        List<Patient> results = patientDAO.searchPatients(keyword);
        for (Patient p : results) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getAge(),
                    p.getGender(),
                    p.getPhone(),
                    p.getBloodGroup(),
                    p.getAddress(),
                    p.getMedicalHistory()
            });
        }
    }

    private void editSelectedPatient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient from the table to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        Patient p = patientDAO.getPatientById(id);
        if (p != null) {
            showAddEditDialog(p);
        }
    }

    private void deleteSelectedPatient() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete patient: " + name + " (ID: " + id + ")?\nThis will also remove associated appointments and bills.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = patientDAO.deletePatient(id);
            if (success) {
                JOptionPane.showMessageDialog(this, "Patient deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadPatientData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete patient from database.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showAddEditDialog(Patient existing) {
        boolean isEdit = (existing != null);
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isEdit ? "Edit Patient" : "Add New Patient", true);
        dialog.setSize(440, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridLayout(8, 2, 8, 10));
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JTextField nameF = new JTextField(isEdit ? existing.getName() : "");
        JTextField ageF = new JTextField(isEdit ? String.valueOf(existing.getAge()) : "");
        JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        if (isEdit) genderBox.setSelectedItem(existing.getGender());

        JTextField phoneF = new JTextField(isEdit ? existing.getPhone() : "");
        JComboBox<String> bloodBox = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        if (isEdit) bloodBox.setSelectedItem(existing.getBloodGroup());

        JTextField addrF = new JTextField(isEdit ? existing.getAddress() : "");
        JTextField medHistF = new JTextField(isEdit ? existing.getMedicalHistory() : "");

        panel.add(new JLabel("Full Name *:")); panel.add(nameF);
        panel.add(new JLabel("Age *:")); panel.add(ageF);
        panel.add(new JLabel("Gender:")); panel.add(genderBox);
        panel.add(new JLabel("Phone *:")); panel.add(phoneF);
        panel.add(new JLabel("Blood Group:")); panel.add(bloodBox);
        panel.add(new JLabel("Address:")); panel.add(addrF);
        panel.add(new JLabel("Medical History:")); panel.add(medHistF);

        JButton saveBtn = new JButton(isEdit ? "Update Patient" : "Save Patient");
        saveBtn.setBackground(new Color(37, 99, 235));
        saveBtn.setForeground(Color.WHITE);

        saveBtn.addActionListener(e -> {
            String name = nameF.getText().trim();
            String ageStr = ageF.getText().trim();
            String phone = phoneF.getText().trim();

            if (name.isEmpty() || ageStr.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name, Age, and Phone are required fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int age;
            try {
                age = Integer.parseInt(ageStr);
                if (age <= 0 || age > 130) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid age (1-130).", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (isEdit) {
                existing.setName(name);
                existing.setAge(age);
                existing.setGender((String) genderBox.getSelectedItem());
                existing.setPhone(phone);
                existing.setBloodGroup((String) bloodBox.getSelectedItem());
                existing.setAddress(addrF.getText().trim());
                existing.setMedicalHistory(medHistF.getText().trim());

                if (patientDAO.updatePatient(existing)) {
                    JOptionPane.showMessageDialog(dialog, "Patient updated successfully!");
                    dialog.dispose();
                    loadPatientData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update patient.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                Patient newP = new Patient(0, name, age, (String) genderBox.getSelectedItem(), phone,
                        (String) bloodBox.getSelectedItem(), addrF.getText().trim(), medHistF.getText().trim());
                if (patientDAO.addPatient(newP)) {
                    JOptionPane.showMessageDialog(dialog, "Patient registered successfully with ID: " + newP.getId());
                    dialog.dispose();
                    loadPatientData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add patient.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        panel.add(new JLabel("")); // spacer
        panel.add(saveBtn);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void exportToCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("patients_report.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(new FileWriter(target))) {
                writer.println("ID,Name,Age,Gender,Phone,Blood Group,Address,Medical History");
                List<Patient> list = patientDAO.getAllPatients();
                for (Patient p : list) {
                    writer.printf("%d,\"%s\",%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                            p.getId(), p.getName(), p.getAge(), p.getGender(),
                            p.getPhone(), p.getBloodGroup(), p.getAddress(), p.getMedicalHistory());
                }
                JOptionPane.showMessageDialog(this, "Exported successfully to:\n" + target.getAbsolutePath(), "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
