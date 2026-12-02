package com.medcare;

import com.medcare.config.DatabaseConfig;
import com.medcare.ui.LoginFrame;

import javax.swing.*;

/**
 * Main application entry point for MedCare Pro.
 * Initializes Look-and-Feel, Database, and launches the login window.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Setup Modern FlatLaf Look and Feel (graceful fallback)
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }

        // 2. Initialize Database tables and sample seed records
        System.out.println("Initializing MedCare Pro Database (" + DatabaseConfig.getDbType() + ")...");
        DatabaseConfig.initializeDatabase();
        System.out.println("Database successfully connected & initialized!");

        // 3. Launch UI on Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
