package com.medcare.dao;

import com.medcare.config.DatabaseConfig;
import com.medcare.model.Bill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {

    public boolean generateBill(Bill b) {
        String sql = "INSERT INTO bills (patient_id, appointment_id, consultation_fee, treatment_charges, "
                   + "medicine_charges, discount, total_amount, payment_status, payment_mode) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, b.getPatientId());
            if (b.getAppointmentId() > 0) {
                ps.setInt(2, b.getAppointmentId());
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setDouble(3, b.getConsultationFee());
            ps.setDouble(4, b.getTreatmentCharges());
            ps.setDouble(5, b.getMedicineCharges());
            ps.setDouble(6, b.getDiscount());
            ps.setDouble(7, b.getTotalAmount());
            ps.setString(8, b.getPaymentStatus() != null ? b.getPaymentStatus() : "PAID");
            ps.setString(9, b.getPaymentMode() != null ? b.getPaymentMode() : "CASH");

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        b.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error generating bill: " + e.getMessage());
        }
        return false;
    }

    public boolean updatePaymentStatus(int billId, String status) {
        String sql = "UPDATE bills SET payment_status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, billId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating payment status: " + e.getMessage());
        }
        return false;
    }

    public List<Bill> getAllBills() {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT b.*, p.name AS patient_name FROM bills b "
                   + "JOIN patients p ON b.patient_id = p.id "
                   + "ORDER BY b.id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(extractBill(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching bills: " + e.getMessage());
        }
        return list;
    }

    public Bill getBillById(int id) {
        String sql = "SELECT b.*, p.name AS patient_name FROM bills b "
                   + "JOIN patients p ON b.patient_id = p.id "
                   + "WHERE b.id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractBill(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching bill by id: " + e.getMessage());
        }
        return null;
    }

    public double getTotalRevenue() {
        String sql = "SELECT SUM(total_amount) AS revenue FROM bills WHERE payment_status = 'PAID'";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble("revenue");
            }
        } catch (SQLException e) {
            System.err.println("Error getting revenue: " + e.getMessage());
        }
        return 0.0;
    }

    private Bill extractBill(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setId(rs.getInt("id"));
        b.setPatientId(rs.getInt("patient_id"));
        b.setPatientName(rs.getString("patient_name"));
        b.setAppointmentId(rs.getInt("appointment_id"));
        b.setConsultationFee(rs.getDouble("consultation_fee"));
        b.setTreatmentCharges(rs.getDouble("treatment_charges"));
        b.setMedicineCharges(rs.getDouble("medicine_charges"));
        b.setDiscount(rs.getDouble("discount"));
        b.setTotalAmount(rs.getDouble("total_amount"));
        b.setPaymentStatus(rs.getString("payment_status"));
        b.setPaymentMode(rs.getString("payment_mode"));
        b.setBillDate(rs.getTimestamp("bill_date"));
        return b;
    }
}
