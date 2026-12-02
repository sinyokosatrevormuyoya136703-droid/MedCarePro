package com.medcare.dao;

import com.medcare.config.DatabaseConfig;
import com.medcare.model.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    public boolean addDoctor(Doctor d) {
        String sql = "INSERT INTO doctors (name, specialization, qualification, phone, email, consultation_fee, available_days, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getQualification());
            ps.setString(4, d.getPhone());
            ps.setString(5, d.getEmail());
            ps.setDouble(6, d.getConsultationFee());
            ps.setString(7, d.getAvailableDays());
            ps.setString(8, d.getStatus());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        d.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding doctor: " + e.getMessage());
        }
        return false;
    }

    public boolean updateDoctor(Doctor d) {
        String sql = "UPDATE doctors SET name = ?, specialization = ?, qualification = ?, phone = ?, "
                   + "email = ?, consultation_fee = ?, available_days = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getQualification());
            ps.setString(4, d.getPhone());
            ps.setString(5, d.getEmail());
            ps.setDouble(6, d.getConsultationFee());
            ps.setString(7, d.getAvailableDays());
            ps.setString(8, d.getStatus());
            ps.setInt(9, d.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating doctor: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteDoctor(int id) {
        String sql = "DELETE FROM doctors WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting doctor: " + e.getMessage());
        }
        return false;
    }

    public List<Doctor> getAllDoctors() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(extractDoctor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching doctors: " + e.getMessage());
        }
        return list;
    }

    public List<Doctor> getAvailableDoctors() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors WHERE status = 'AVAILABLE' ORDER BY name ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(extractDoctor(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching available doctors: " + e.getMessage());
        }
        return list;
    }

    public Doctor getDoctorById(int id) {
        String sql = "SELECT * FROM doctors WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractDoctor(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching doctor by id: " + e.getMessage());
        }
        return null;
    }

    public int getTotalDoctorsCount() {
        String sql = "SELECT COUNT(*) AS total FROM doctors";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Error getting doctor count: " + e.getMessage());
        }
        return 0;
    }

    private Doctor extractDoctor(ResultSet rs) throws SQLException {
        Doctor d = new Doctor();
        d.setId(rs.getInt("id"));
        d.setName(rs.getString("name"));
        d.setSpecialization(rs.getString("specialization"));
        d.setQualification(rs.getString("qualification"));
        d.setPhone(rs.getString("phone"));
        d.setEmail(rs.getString("email"));
        d.setConsultationFee(rs.getDouble("consultation_fee"));
        d.setAvailableDays(rs.getString("available_days"));
        d.setStatus(rs.getString("status"));
        return d;
    }
}
