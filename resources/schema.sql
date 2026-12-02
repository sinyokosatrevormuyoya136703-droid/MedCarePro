-- ====================================================================
-- AJT Mini Project: Smart Hospital & Clinic Management System (MedCare Pro)
-- Database Schema for MySQL / SQLite
-- ====================================================================

-- 1. Users Table (for Authentication & Role-Based Access)
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STAFF',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Doctors Table
CREATE TABLE IF NOT EXISTS doctors (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    qualification VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    consultation_fee DOUBLE NOT NULL DEFAULT 500.0,
    available_days VARCHAR(100) DEFAULT 'Mon-Fri',
    status VARCHAR(20) DEFAULT 'AVAILABLE'
);

-- 3. Patients Table
CREATE TABLE IF NOT EXISTS patients (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(100) NOT NULL,
    age INTEGER NOT NULL,
    gender VARCHAR(10) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    blood_group VARCHAR(10),
    address TEXT,
    medical_history TEXT,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Appointments Table
CREATE TABLE IF NOT EXISTS appointments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    patient_id INTEGER NOT NULL,
    doctor_id INTEGER NOT NULL,
    appointment_date VARCHAR(20) NOT NULL,
    appointment_time VARCHAR(20) NOT NULL,
    reason TEXT,
    status VARCHAR(20) DEFAULT 'SCHEDULED', -- SCHEDULED, COMPLETED, CANCELLED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
);

-- 5. Bills / Invoices Table
CREATE TABLE IF NOT EXISTS bills (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    patient_id INTEGER NOT NULL,
    appointment_id INTEGER,
    consultation_fee DOUBLE NOT NULL DEFAULT 0.0,
    treatment_charges DOUBLE NOT NULL DEFAULT 0.0,
    medicine_charges DOUBLE NOT NULL DEFAULT 0.0,
    discount DOUBLE NOT NULL DEFAULT 0.0,
    total_amount DOUBLE NOT NULL,
    payment_status VARCHAR(20) DEFAULT 'PAID', -- PAID, PENDING
    payment_mode VARCHAR(30) DEFAULT 'CASH',  -- CASH, CARD, UPI
    bill_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE SET NULL
);

-- Sample Initial Data
INSERT OR IGNORE INTO users (id, username, password, full_name, role) VALUES 
(1, 'admin', 'admin123', 'System Administrator', 'ADMIN'),
(2, 'receptionist', 'rec123', 'Front Desk Staff', 'RECEPTIONIST');

INSERT OR IGNORE INTO doctors (id, name, specialization, qualification, phone, email, consultation_fee, available_days, status) VALUES
(1, 'Dr. Rajesh Sharma', 'Cardiologist', 'MD, DM (Cardiology)', '9876543210', 'dr.sharma@medcare.com', 800.0, 'Mon-Sat', 'AVAILABLE'),
(2, 'Dr. Priya Patel', 'General Physician', 'MBBS, MD', '9876543211', 'dr.priya@medcare.com', 500.0, 'Mon-Fri', 'AVAILABLE'),
(3, 'Dr. Amit Verma', 'Orthopedic Surgeon', 'MS (Ortho)', '9876543212', 'dr.verma@medcare.com', 750.0, 'Tue, Thu, Sat', 'AVAILABLE'),
(4, 'Dr. Ananya Sen', 'Pediatrician', 'MD (Pediatrics)', '9876543213', 'dr.sen@medcare.com', 600.0, 'Mon-Fri', 'AVAILABLE');

INSERT OR IGNORE INTO patients (id, name, age, gender, phone, blood_group, address, medical_history) VALUES
(1, 'Rohan Mehta', 28, 'Male', '9898012345', 'B+', 'A-102 Sunrise Heights, City', 'Mild Hypertension'),
(2, 'Sneha Joshi', 34, 'Female', '9898012346', 'O+', '45 Green Park Avenue, City', 'None'),
(3, 'Kavita Dave', 52, 'Female', '9898012347', 'A+', '12 Lake View Society, City', 'Type 2 Diabetes'),
(4, 'Vikas Shah', 45, 'Male', '9898012348', 'AB+', '89 MG Road, City', 'Knee Pain');

INSERT OR IGNORE INTO appointments (id, patient_id, doctor_id, appointment_date, appointment_time, reason, status) VALUES
(1, 1, 1, '2026-11-20', '10:00 AM', 'Routine cardiac follow-up', 'SCHEDULED'),
(2, 2, 2, '2026-11-20', '11:30 AM', 'Viral fever and fatigue', 'SCHEDULED'),
(3, 3, 2, '2026-11-20', '02:00 PM', 'Blood sugar consultation', 'SCHEDULED'),
(4, 4, 3, '2026-11-21', '04:00 PM', 'Right knee arthroscopy follow-up', 'SCHEDULED');

INSERT OR IGNORE INTO bills (id, patient_id, appointment_id, consultation_fee, treatment_charges, medicine_charges, discount, total_amount, payment_status, payment_mode) VALUES
(1, 1, 1, 800.0, 200.0, 450.0, 50.0, 1400.0, 'PAID', 'UPI'),
(2, 2, 2, 500.0, 0.0, 250.0, 0.0, 750.0, 'PAID', 'CASH'),
(3, 3, 3, 500.0, 100.0, 600.0, 50.0, 1150.0, 'PAID', 'CARD');
