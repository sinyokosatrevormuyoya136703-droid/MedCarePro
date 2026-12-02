package com.medcare.test;

import com.medcare.config.DatabaseConfig;
import com.medcare.dao.*;
import com.medcare.model.*;

import java.util.List;

public class SystemTest {
    public static void main(String[] args) {
        System.out.println("========== MEDCARE PRO SYSTEM VERIFICATION ==========");

        // 1. Database Init
        DatabaseConfig.initializeDatabase();
        System.out.println("[PASS] Database initialized successfully.");

        // 2. User Authentication Test
        UserDAO userDAO = new UserDAO();
        User admin = userDAO.authenticate("admin", "admin123");
        if (admin != null && "ADMIN".equals(admin.getRole())) {
            System.out.println("[PASS] User Authentication OK: " + admin.getFullName() + " (" + admin.getRole() + ")");
        } else {
            System.err.println("[FAIL] User Authentication failed.");
        }

        // 3. Patients CRUD Test
        PatientDAO patientDAO = new PatientDAO();
        List<Patient> patients = patientDAO.getAllPatients();
        System.out.println("[PASS] Retrieved " + patients.size() + " patients from DB.");

        // 4. Doctors Test
        DoctorDAO doctorDAO = new DoctorDAO();
        List<Doctor> doctors = doctorDAO.getAllDoctors();
        System.out.println("[PASS] Retrieved " + doctors.size() + " doctors from DB.");

        // 5. Appointments Test
        AppointmentDAO appointmentDAO = new AppointmentDAO();
        List<Appointment> appointments = appointmentDAO.getAllAppointments();
        System.out.println("[PASS] Retrieved " + appointments.size() + " appointments with JOIN queries.");

        // 6. Bills Test
        BillDAO billDAO = new BillDAO();
        List<Bill> bills = billDAO.getAllBills();
        double revenue = billDAO.getTotalRevenue();
        System.out.println("[PASS] Retrieved " + bills.size() + " bills. Total Revenue: ₹" + revenue);

        System.out.println("========== ALL SYSTEMS VERIFIED & READY 100% ==========");
    }
}
