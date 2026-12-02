package com.medcare.ui;

import com.medcare.dao.UserDAO;
import com.medcare.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {

    private final JTextField userField;
    private final JPasswordField passField;
    private final UserDAO userDAO;

    public LoginFrame() {
        super("MedCare Pro - Hospital Management System | Login");
        this.userDAO = new UserDAO();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 520);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        mainPanel.setBackground(new Color(248, 250, 252));

        // Header Panel
        JPanel headerPanel = new JPanel(new GridLayout(3, 1, 4, 4));
        headerPanel.setOpaque(false);

        JLabel logoLabel = new JLabel("+", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 44));
        logoLabel.setForeground(new Color(37, 99, 235));

        JLabel titleLabel = new JLabel("MedCare Pro", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(15, 23, 42));

        JLabel subtitleLabel = new JLabel("Hospital & Clinic Management System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(100, 116, 139));

        headerPanel.add(logoLabel);
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(new EmptyBorder(25, 0, 15, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // Username
        JLabel uLabel = new JLabel("Username");
        uLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        uLabel.setForeground(new Color(51, 65, 85));
        userField = new JTextField("admin");
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userField.setPreferredSize(new Dimension(0, 38));

        // Password
        JLabel pLabel = new JLabel("Password");
        pLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pLabel.setForeground(new Color(51, 65, 85));
        passField = new JPasswordField("admin123");
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passField.setPreferredSize(new Dimension(0, 38));

        gbc.gridy = 0; formPanel.add(uLabel, gbc);
        gbc.gridy = 1; formPanel.add(userField, gbc);
        gbc.gridy = 2; formPanel.add(pLabel, gbc);
        gbc.gridy = 3; formPanel.add(passField, gbc);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton loginBtn = new JButton("Sign In to Portal");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(new Color(37, 99, 235));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.setPreferredSize(new Dimension(0, 42));

        JButton demoBtn = new JButton("Use Demo Credentials (admin / admin123)");
        demoBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        demoBtn.setBackground(new Color(226, 232, 240));
        demoBtn.setForeground(new Color(71, 85, 105));
        demoBtn.setFocusPainted(false);
        demoBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginBtn.addActionListener(e -> attemptLogin());
        demoBtn.addActionListener(e -> {
            userField.setText("admin");
            passField.setText("admin123");
        });

        // Enter key shortcut
        KeyAdapter enterKey = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    attemptLogin();
                }
            }
        };
        userField.addKeyListener(enterKey);
        passField.addKeyListener(enterKey);

        btnPanel.add(loginBtn);
        btnPanel.add(demoBtn);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void attemptLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter both username and password.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = userDAO.authenticate(username, password);
        if (user != null) {
            JOptionPane.showMessageDialog(this,
                    "Welcome back, " + user.getFullName() + "!\nRole: " + user.getRole(),
                    "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            SwingUtilities.invokeLater(() -> {
                MainDashboard dashboard = new MainDashboard(user);
                dashboard.setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this,
                    "Invalid username or password.\nDefault credentials:\n- admin / admin123\n- receptionist / rec123",
                    "Authentication Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
