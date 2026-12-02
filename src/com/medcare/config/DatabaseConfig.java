package com.medcare.config;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * DatabaseConfig manages JDBC database connections and initialization.
 * Supports both SQLite (zero-config local file) and MySQL (standard enterprise RDBMS).
 */
public class DatabaseConfig {

    private static String dbType = "sqlite";
    private static String dbUrl = "jdbc:sqlite:medcare.db";
    private static String dbUser = "";
    private static String dbPassword = "";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            if (in != null) {
                props.load(in);
                dbType = props.getProperty("db.type", "sqlite").trim().toLowerCase();
                if ("mysql".equals(dbType)) {
                    dbUrl = props.getProperty("mysql.url", "jdbc:mysql://localhost:3306/medcare_db");
                    dbUser = props.getProperty("mysql.user", "root");
                    dbPassword = props.getProperty("mysql.password", "");
                } else {
                    dbUrl = props.getProperty("sqlite.url", "jdbc:sqlite:medcare.db");
                }
            } else {
                // Fallback default
                dbType = "sqlite";
                dbUrl = "jdbc:sqlite:medcare.db";
            }
            String envDbType = System.getenv("DB_TYPE");
            if (envDbType != null && !envDbType.isBlank()) {
                dbType = envDbType.trim().toLowerCase();
            }
            if ("mysql".equals(dbType)) {
                if (System.getenv("MYSQL_URL") != null) dbUrl = System.getenv("MYSQL_URL");
                if (System.getenv("MYSQL_USER") != null) dbUser = System.getenv("MYSQL_USER");
                if (System.getenv("MYSQL_PASSWORD") != null) dbPassword = System.getenv("MYSQL_PASSWORD");
            } else if (System.getenv("SQLITE_URL") != null) {
                dbUrl = System.getenv("SQLITE_URL");
            }
        } catch (Exception e) {
            System.err.println("Note: Using default SQLite database settings. (" + e.getMessage() + ")");
            dbType = "sqlite";
            dbUrl = "jdbc:sqlite:medcare.db";
        }
    }

    /**
     * Obtains a new JDBC Connection to the configured database.
     * @return Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        try {
            if ("mysql".equals(dbType)) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
            } else {
                Class.forName("org.sqlite.JDBC");
                return DriverManager.getConnection(dbUrl);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC Driver not found: " + e.getMessage(), e);
        }
    }

    /**
     * Initializes database tables and default seed data if not present.
     */
    public static void initializeDatabase() {
        String autoInc = "mysql".equals(dbType) ? "INT AUTO_INCREMENT PRIMARY KEY" : "INTEGER PRIMARY KEY AUTOINCREMENT";

        String createUsers = "CREATE TABLE IF NOT EXISTS users ("
                + "id " + autoInc + ", "
                + "username VARCHAR(50) NOT NULL UNIQUE, "
                + "password VARCHAR(100) NOT NULL, "
                + "full_name VARCHAR(100) NOT NULL, "
                + "role VARCHAR(20) NOT NULL DEFAULT 'STAFF', "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ");";

        String createDoctors = "CREATE TABLE IF NOT EXISTS doctors ("
                + "id " + autoInc + ", "
                + "name VARCHAR(100) NOT NULL, "
                + "specialization VARCHAR(100) NOT NULL, "
                + "qualification VARCHAR(100), "
                + "phone VARCHAR(20), "
                + "email VARCHAR(100), "
                + "consultation_fee DOUBLE NOT NULL DEFAULT 500.0, "
                + "available_days VARCHAR(100) DEFAULT 'Mon-Fri', "
                + "status VARCHAR(20) DEFAULT 'AVAILABLE'"
                + ");";

        String createPatients = "CREATE TABLE IF NOT EXISTS patients ("
                + "id " + autoInc + ", "
                + "name VARCHAR(100) NOT NULL, "
                + "age INTEGER NOT NULL, "
                + "gender VARCHAR(10) NOT NULL, "
                + "phone VARCHAR(20) NOT NULL, "
                + "blood_group VARCHAR(10), "
                + "address TEXT, "
                + "medical_history TEXT, "
                + "registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ");";

        String createAppointments = "CREATE TABLE IF NOT EXISTS appointments ("
                + "id " + autoInc + ", "
                + "patient_id INTEGER NOT NULL, "
                + "doctor_id INTEGER NOT NULL, "
                + "appointment_date VARCHAR(20) NOT NULL, "
                + "appointment_time VARCHAR(20) NOT NULL, "
                + "reason TEXT, "
                + "status VARCHAR(20) DEFAULT 'SCHEDULED', "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ");";

        String createBills = "CREATE TABLE IF NOT EXISTS bills ("
                + "id " + autoInc + ", "
                + "patient_id INTEGER NOT NULL, "
                + "appointment_id INTEGER, "
                + "consultation_fee DOUBLE NOT NULL DEFAULT 0.0, "
                + "treatment_charges DOUBLE NOT NULL DEFAULT 0.0, "
                + "medicine_charges DOUBLE NOT NULL DEFAULT 0.0, "
                + "discount DOUBLE NOT NULL DEFAULT 0.0, "
                + "total_amount DOUBLE NOT NULL, "
                + "payment_status VARCHAR(20) DEFAULT 'PAID', "
                + "payment_mode VARCHAR(30) DEFAULT 'CASH', "
                + "bill_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ");";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createDoctors);
            stmt.execute(createPatients);
            stmt.execute(createAppointments);
            stmt.execute(createBills);

            // Check if users table is empty; if so, populate initial records
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS cnt FROM users");
            if (rs.next() && rs.getInt("cnt") == 0) {
                seedInitialData(stmt);
            }
            rs.close();
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seedInitialData(Statement stmt) throws SQLException {
        stmt.executeUpdate("INSERT INTO users (username, password, full_name, role) VALUES "
                + "('admin', 'admin123', 'Hospital Administrator', 'ADMIN'), "
                + "('receptionist', 'rec123', 'Front Desk Staff', 'RECEPTIONIST')");

        stmt.executeUpdate("INSERT INTO doctors (name, specialization, qualification, phone, email, consultation_fee, available_days, status) VALUES "
                + "('Dr. Rajesh Sharma', 'Cardiologist', 'MD, DM (Cardiology)', '9876543210', 'dr.sharma@medcare.com', 800.0, 'Mon-Sat', 'AVAILABLE'), "
                + "('Dr. Priya Patel', 'General Physician', 'MBBS, MD', '9876543211', 'dr.priya@medcare.com', 500.0, 'Mon-Fri', 'AVAILABLE'), "
                + "('Dr. Amit Verma', 'Orthopedic Surgeon', 'MS (Ortho)', '9876543212', 'dr.verma@medcare.com', 750.0, 'Tue, Thu, Sat', 'AVAILABLE'), "
                + "('Dr. Ananya Sen', 'Pediatrician', 'MD (Pediatrics)', '9876543213', 'dr.sen@medcare.com', 600.0, 'Mon-Fri', 'AVAILABLE')");

        stmt.executeUpdate("INSERT INTO patients (name, age, gender, phone, blood_group, address, medical_history) VALUES "
                + "('Rohan Mehta', 28, 'Male', '9898012345', 'B+', 'A-102 Sunrise Heights', 'Mild Hypertension'), "
                + "('Sneha Joshi', 34, 'Female', '9898012346', 'O+', '45 Green Park Avenue', 'Seasonal Allergy'), "
                + "('Kavita Dave', 52, 'Female', '9898012347', 'A+', '12 Lake View Society', 'Type 2 Diabetes'), "
                + "('Vikas Shah', 45, 'Male', '9898012348', 'AB+', '89 MG Road', 'Right Knee Joint Pain')");

        stmt.executeUpdate("INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason, status) VALUES "
                + "(1, 1, '2026-11-20', '10:00 AM', 'Routine cardiac follow-up', 'SCHEDULED'), "
                + "(2, 2, '2026-11-20', '11:30 AM', 'Viral fever and fatigue', 'SCHEDULED'), "
                + "(3, 2, '2026-11-20', '02:00 PM', 'Blood sugar checkup', 'SCHEDULED'), "
                + "(4, 3, '2026-11-21', '04:00 PM', 'Joint checkup', 'SCHEDULED')");

        stmt.executeUpdate("INSERT INTO bills (patient_id, appointment_id, consultation_fee, treatment_charges, medicine_charges, discount, total_amount, payment_status, payment_mode) VALUES "
                + "(1, 1, 800.0, 200.0, 450.0, 50.0, 1400.0, 'PAID', 'UPI'), "
                + "(2, 2, 500.0, 0.0, 250.0, 0.0, 750.0, 'PAID', 'CASH'), "
                + "(3, 3, 500.0, 100.0, 600.0, 50.0, 1150.0, 'PAID', 'CARD')");
    }

    public static String getDbType() {
        return dbType;
    }
}
