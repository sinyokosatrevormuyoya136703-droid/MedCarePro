package com.medcare.ui;

import com.medcare.dao.AppointmentDAO;
import com.medcare.dao.DoctorDAO;
import com.medcare.dao.PatientDAO;
import com.medcare.model.Appointment;
import com.medcare.model.Doctor;
import com.medcare.model.Patient;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class AppointmentPanel extends JPanel {

    private final AppointmentDAO appointmentDAO;
    private final PatientDAO patientDAO;
    private final DoctorDAO doctorDAO;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> filterBox;

    public AppointmentPanel() {
        this.appointmentDAO = new AppointmentDAO();
        this.patientDAO = new PatientDAO();
        this.doctorDAO = new DoctorDAO();

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(new Color(248, 250, 252));

        // Top Toolbar
        JPanel topBar = new JPanel(new BorderLayout(10, 10));
        topBar.setOpaque(false);

        JLabel heading = new JLabel("Appointments Schedule");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(new Color(15, 23, 42));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        filterBox = new JComboBox<>(new String[]{"All Statuses", "SCHEDULED", "COMPLETED", "CANCELLED"});
        filterBox.setPreferredSize(new Dimension(140, 34));
        filterBox.addActionListener(e -> applyFilter());

        JButton bookBtn = new JButton("+ Book Appointment");
        bookBtn.setBackground(new Color(37, 99, 235));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        bookBtn.setFocusPainted(false);
        bookBtn.addActionListener(e -> showBookDialog());

        JButton completeBtn = new JButton("Mark Completed");
        completeBtn.addActionListener(e -> updateStatus("COMPLETED"));

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setForeground(new Color(220, 38, 38));
        cancelBtn.addActionListener(e -> updateStatus("CANCELLED"));

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.addActionListener(e -> deleteSelected());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadAppointments());

        actionPanel.add(new JLabel("Filter:"));
        actionPanel.add(filterBox);
        actionPanel.add(bookBtn);
        actionPanel.add(completeBtn);
        actionPanel.add(cancelBtn);
        actionPanel.add(deleteBtn);
        actionPanel.add(refreshBtn);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(actionPanel, BorderLayout.EAST);

        // Table Setup
        String[] columns = {"ID", "Patient Name", "Doctor Name", "Specialization", "Date", "Time", "Reason / Symptoms", "Status"};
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
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setPreferredWidth(95);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);

        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                c.setHorizontalAlignment(SwingConstants.CENTER);
                String status = String.valueOf(value);
                if ("SCHEDULED".equalsIgnoreCase(status)) {
                    c.setForeground(new Color(37, 99, 235));
                    c.setText("● Scheduled");
                } else if ("COMPLETED".equalsIgnoreCase(status)) {
                    c.setForeground(new Color(22, 163, 74));
                    c.setText("✓ Completed");
                } else {
                    c.setForeground(new Color(220, 38, 38));
                    c.setText("✕ Cancelled");
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        loadAppointments();
    }

    public void loadAppointments() {
        tableModel.setRowCount(0);
        List<Appointment> list = appointmentDAO.getAllAppointments();
        for (Appointment a : list) {
            tableModel.addRow(new Object[]{
                    a.getId(),
                    a.getPatientName(),
                    a.getDoctorName(),
                    a.getDoctorSpecialization(),
                    a.getAppointmentDate(),
                    a.getAppointmentTime(),
                    a.getReason(),
                    a.getStatus()
            });
        }
    }

    private void applyFilter() {
        String filter = (String) filterBox.getSelectedItem();
        if (filter == null || "All Statuses".equalsIgnoreCase(filter)) {
            loadAppointments();
            return;
        }
        tableModel.setRowCount(0);
        List<Appointment> list = appointmentDAO.getAppointmentsByStatus(filter);
        for (Appointment a : list) {
            tableModel.addRow(new Object[]{
                    a.getId(),
                    a.getPatientName(),
                    a.getDoctorName(),
                    a.getDoctorSpecialization(),
                    a.getAppointmentDate(),
                    a.getAppointmentTime(),
                    a.getReason(),
                    a.getStatus()
            });
        }
    }

    private void updateStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment from the table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (appointmentDAO.updateStatus(id, newStatus)) {
            JOptionPane.showMessageDialog(this, "Appointment status updated to " + newStatus, "Status Updated", JOptionPane.INFORMATION_MESSAGE);
            applyFilter();
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete appointment ID: " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            appointmentDAO.deleteAppointment(id);
            applyFilter();
        }
    }

    private void showBookDialog() {
        List<Patient> patients = patientDAO.getAllPatients();
        List<Doctor> doctors = doctorDAO.getAvailableDoctors();

        if (patients.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No patients found in the system. Please add a patient first.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (doctors.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available doctors found. Please ensure at least one doctor is marked AVAILABLE.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Book Patient Appointment", true);
        dialog.setSize(460, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 12));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JComboBox<Patient> patCombo = new JComboBox<>(patients.toArray(new Patient[0]));
        JComboBox<Doctor> docCombo = new JComboBox<>(doctors.toArray(new Doctor[0]));

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        JTextField dateField = new JTextField(today);

        String[] slots = {"09:00 AM", "09:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM",
                          "02:00 PM", "02:30 PM", "03:00 PM", "03:30 PM", "04:00 PM", "04:30 PM", "05:00 PM"};
        JComboBox<String> slotCombo = new JComboBox<>(slots);

        JTextField reasonField = new JTextField("General Consultation");

        panel.add(new JLabel("Select Patient *:")); panel.add(patCombo);
        panel.add(new JLabel("Select Doctor *:")); panel.add(docCombo);
        panel.add(new JLabel("Date (YYYY-MM-DD) *:")); panel.add(dateField);
        panel.add(new JLabel("Time Slot *:")); panel.add(slotCombo);
        panel.add(new JLabel("Reason / Symptoms:")); panel.add(reasonField);

        JButton submitBtn = new JButton("Confirm Booking");
        submitBtn.setBackground(new Color(37, 99, 235));
        submitBtn.setForeground(Color.WHITE);

        submitBtn.addActionListener(e -> {
            Patient selPatient = (Patient) patCombo.getSelectedItem();
            Doctor selDoc = (Doctor) docCombo.getSelectedItem();
            String dateStr = dateField.getText().trim();
            String slotStr = (String) slotCombo.getSelectedItem();
            String reason = reasonField.getText().trim();

            if (selPatient == null || selDoc == null || dateStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Appointment a = new Appointment(0, selPatient.getId(), selDoc.getId(), dateStr, slotStr, reason, "SCHEDULED");
            if (appointmentDAO.bookAppointment(a)) {
                JOptionPane.showMessageDialog(dialog, "Appointment booked successfully for " + selPatient.getName() + " with " + selDoc.getName());
                dialog.dispose();
                applyFilter();
            } else {
                JOptionPane.showMessageDialog(dialog, "Database error: Could not save appointment.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(new JLabel(""));
        panel.add(submitBtn);

        dialog.add(panel);
        dialog.setVisible(true);
    }
}
