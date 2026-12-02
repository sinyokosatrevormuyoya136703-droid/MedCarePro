package com.medcare.test;

import com.medcare.config.DatabaseConfig;
import com.medcare.dao.UserDAO;
import com.medcare.model.User;
import com.medcare.ui.LoginFrame;
import com.medcare.ui.MainDashboard;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Utility to render real screenshots of the Swing UI panels into screenshots/ for documentation.
 */
public class ScreenshotCapture {

    public static void main(String[] args) throws Exception {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception ignored) {}

        DatabaseConfig.initializeDatabase();
        File dir = new File("screenshots");
        if (!dir.exists()) dir.mkdirs();

        SwingUtilities.invokeAndWait(() -> {
            try {
                // 1. Login Frame
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
                login.validate();
                saveComponent(login.getContentPane(), new File(dir, "01_login_screen.png"));
                login.dispose();

                // 2. Dashboard Tabs
                User admin = new UserDAO().authenticate("admin", "admin123");
                if (admin == null) {
                    admin = new User(1, "admin", "admin123", "Hospital Administrator", "ADMIN");
                }
                MainDashboard dash = new MainDashboard(admin);
                dash.setVisible(true);
                dash.validate();

                JTabbedPane tabs = findTabbedPane(dash.getContentPane());
                if (tabs != null) {
                    String[] names = {
                        "02_patients_management.png",
                        "03_doctors_directory.png",
                        "04_appointments_schedule.png",
                        "05_billing_invoices.png",
                        "06_reports_analytics.png"
                    };
                    for (int i = 0; i < Math.min(tabs.getTabCount(), names.length); i++) {
                        tabs.setSelectedIndex(i);
                        dash.validate();
                        dash.getContentPane().doLayout();
                        saveComponent(dash.getContentPane(), new File(dir, names[i]));
                    }
                }
                dash.dispose();
                System.out.println("Screenshots saved successfully in " + dir.getAbsolutePath());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        System.exit(0);
    }

    private static JTabbedPane findTabbedPane(Container c) {
        for (Component comp : c.getComponents()) {
            if (comp instanceof JTabbedPane tp) return tp;
            if (comp instanceof Container child) {
                JTabbedPane found = findTabbedPane(child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void saveComponent(Component comp, File out) throws Exception {
        int w = Math.max(comp.getWidth(), 1);
        int h = Math.max(comp.getHeight(), 1);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        comp.paintAll(g2);
        g2.dispose();
        ImageIO.write(img, "png", out);
    }
}
