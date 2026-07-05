package dao;

import exception.DuplicatePatientException;
import exception.PatientNotFoundException;
import model.Patient;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Patient. Handles all JDBC interaction with the
 * 'patient' table using PreparedStatements and proper resource closing
 * (try-with-resources).
 */
public class PatientDAO {

    public void addPatient(Patient p) throws DuplicatePatientException, SQLException {
        if (patientExists(p.getId())) {
            throw new DuplicatePatientException("Patient with ID " + p.getId() + " already exists.");
        }
        String sql = "INSERT INTO patient (patient_id, name, age, gender, blood_group, phone, address, disease, doctor_id) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getName());
            ps.setInt(3, p.getAge());
            ps.setString(4, p.getGender());
            ps.setString(5, p.getBloodGroup());
            ps.setString(6, p.getContactNumber());
            ps.setString(7, p.getAddress());
            ps.setString(8, p.getDisease());
            ps.setInt(9, p.getDoctorAssignedId());
            ps.executeUpdate();
        }
    }

    public boolean patientExists(int id) throws SQLException {
        String sql = "SELECT patient_id FROM patient WHERE patient_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void updatePatient(Patient p) throws PatientNotFoundException, SQLException {
        String sql = "UPDATE patient SET name=?, age=?, gender=?, blood_group=?, phone=?, address=?, disease=?, doctor_id=? "
                + "WHERE patient_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getAge());
            ps.setString(3, p.getGender());
            ps.setString(4, p.getBloodGroup());
            ps.setString(5, p.getContactNumber());
            ps.setString(6, p.getAddress());
            ps.setString(7, p.getDisease());
            ps.setInt(8, p.getDoctorAssignedId());
            ps.setInt(9, p.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new PatientNotFoundException("Patient with ID " + p.getId() + " not found for update.");
            }
        }
    }

    public void deletePatient(int id) throws PatientNotFoundException, SQLException {
        String sql = "DELETE FROM patient WHERE patient_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new PatientNotFoundException("Patient with ID " + id + " not found for deletion.");
            }
        }
    }

    public Patient getPatientById(int id) throws PatientNotFoundException, SQLException {
        String sql = "SELECT * FROM patient WHERE patient_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new PatientNotFoundException("Patient with ID " + id + " not found.");
    }

    public List<Patient> searchByName(String name) throws SQLException {
        List<Patient> results = new ArrayList<>();
        String sql = "SELECT * FROM patient WHERE name LIKE ?";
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

    public List<Patient> getAllPatients() throws SQLException {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patient";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                patients.add(mapRow(rs));
            }
        }
        return patients;
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        return new Patient(
                rs.getInt("patient_id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("blood_group"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("disease"),
                rs.getInt("doctor_id")
        );
    }
}
