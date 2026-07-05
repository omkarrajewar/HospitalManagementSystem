package dao;

import exception.DoctorNotFoundException;
import model.Doctor;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    public void addDoctor(Doctor d) throws SQLException {
        String sql = "INSERT INTO doctor (doctor_id, name, age, gender, contact_number, specialization, experience, consultation_fee, available_time) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, d.getId());
            ps.setString(2, d.getName());
            ps.setInt(3, d.getAge());
            ps.setString(4, d.getGender());
            ps.setString(5, d.getContactNumber());
            ps.setString(6, d.getSpecialization());
            ps.setInt(7, d.getExperience());
            ps.setDouble(8, d.getConsultationFee());
            ps.setString(9, d.getAvailableTime());
            ps.executeUpdate();
        }
    }

    public void updateDoctor(Doctor d) throws DoctorNotFoundException, SQLException {
        String sql = "UPDATE doctor SET name=?, age=?, gender=?, contact_number=?, specialization=?, experience=?, consultation_fee=?, available_time=? "
                + "WHERE doctor_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setInt(2, d.getAge());
            ps.setString(3, d.getGender());
            ps.setString(4, d.getContactNumber());
            ps.setString(5, d.getSpecialization());
            ps.setInt(6, d.getExperience());
            ps.setDouble(7, d.getConsultationFee());
            ps.setString(8, d.getAvailableTime());
            ps.setInt(9, d.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new DoctorNotFoundException("Doctor with ID " + d.getId() + " not found for update.");
            }
        }
    }

    public void deleteDoctor(int id) throws DoctorNotFoundException, SQLException {
        String sql = "DELETE FROM doctor WHERE doctor_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new DoctorNotFoundException("Doctor with ID " + id + " not found for deletion.");
            }
        }
    }

    public Doctor getDoctorById(int id) throws DoctorNotFoundException, SQLException {
        String sql = "SELECT * FROM doctor WHERE doctor_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new DoctorNotFoundException("Doctor with ID " + id + " not found.");
    }

    public List<Doctor> searchByName(String name) throws SQLException {
        List<Doctor> results = new ArrayList<>();
        String sql = "SELECT * FROM doctor WHERE name LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public List<Doctor> getAllDoctors() throws SQLException {
        List<Doctor> doctors = new ArrayList<>();
        String sql = "SELECT * FROM doctor";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                doctors.add(mapRow(rs));
            }
        }
        return doctors;
    }

    private Doctor mapRow(ResultSet rs) throws SQLException {
        return new Doctor(
                rs.getInt("doctor_id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("contact_number"),
                rs.getString("specialization"),
                rs.getInt("experience"),
                rs.getDouble("consultation_fee"),
                rs.getString("available_time")
        );
    }
}
