package service;

import model.Medicine;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles Medicine CRUD directly via JDBC (kept in the service layer since
 * the project's folder spec only calls out DAOs for Patient/Doctor/Appointment).
 */
public class MedicineService {

    public void addMedicine(Medicine m) throws SQLException {
        String sql = "INSERT INTO medicine (medicine_id, name, company, price, quantity, expiry_date) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, m.getMedicineId());
            ps.setString(2, m.getName());
            ps.setString(3, m.getCompany());
            ps.setDouble(4, m.getPrice());
            ps.setInt(5, m.getQuantity());
            ps.setDate(6, Date.valueOf(m.getExpiryDate()));
            ps.executeUpdate();
        }
    }

    public void updateStock(int medicineId, int newQuantity) throws SQLException {
        String sql = "UPDATE medicine SET quantity=? WHERE medicine_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, newQuantity);
            ps.setInt(2, medicineId);
            ps.executeUpdate();
        }
    }

    public void deleteMedicine(int medicineId) throws SQLException {
        String sql = "DELETE FROM medicine WHERE medicine_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            ps.executeUpdate();
        }
    }

    public List<Medicine> searchByName(String name) throws SQLException {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicine WHERE name LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Medicine> getAllMedicines() throws SQLException {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicine";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Java 8 Stream + Lambda: medicines with quantity below threshold. */
    public List<Medicine> getLowStockAlerts() throws SQLException {
        return getAllMedicines().stream()
                .filter(Medicine::isLowStock)
                .collect(Collectors.toList());
    }

    private Medicine mapRow(ResultSet rs) throws SQLException {
        return new Medicine(
                rs.getInt("medicine_id"),
                rs.getString("name"),
                rs.getString("company"),
                rs.getDouble("price"),
                rs.getInt("quantity"),
                rs.getDate("expiry_date").toLocalDate()
        );
    }
}
