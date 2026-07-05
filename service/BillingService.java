package service;

import model.Bill;
import util.DBConnection;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BillingService {

    private static final double DEFAULT_GST_PERCENT = 18.0;
    private static final String BILL_FOLDER = "reports/bills/";

    public void generateBill(Bill bill) throws SQLException, IOException {
        String sql = "INSERT INTO bill (bill_id, patient_id, consultation_fee, medicine_charges, room_charges, test_charges, gst_percent, bill_date, status) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bill.getBillId());
            ps.setInt(2, bill.getPatientId());
            ps.setDouble(3, bill.getConsultationFee());
            ps.setDouble(4, bill.getMedicineCharges());
            ps.setDouble(5, bill.getRoomCharges());
            ps.setDouble(6, bill.getTestCharges());
            ps.setDouble(7, bill.getGstPercent() > 0 ? bill.getGstPercent() : DEFAULT_GST_PERCENT);
            ps.setDate(8, Date.valueOf(bill.getBillDate() != null ? bill.getBillDate() : LocalDate.now()));
            ps.setString(9, bill.getStatus());
            ps.executeUpdate();
        }
        printBillToFile(bill);
    }

    public void markAsPaid(int billId) throws SQLException {
        String sql = "UPDATE bill SET status='PAID' WHERE bill_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, billId);
            ps.executeUpdate();
        }
    }

    public List<Bill> getAllBills() throws SQLException {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT * FROM bill";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Bill> getPendingBills() throws SQLException {
        return getAllBills().stream()
                .filter(b -> "PENDING".equalsIgnoreCase(b.getStatus()))
                .collect(Collectors.toList());
    }

    public double getTotalRevenue() throws SQLException {
        return getAllBills().stream()
                .filter(b -> "PAID".equalsIgnoreCase(b.getStatus()))
                .mapToDouble(Bill::getTotalAmount)
                .sum();
    }

    /** File Handling: writes a printable bill receipt to a text file for record keeping/printing. */
    private void printBillToFile(Bill bill) throws IOException {
        java.io.File dir = new java.io.File(BILL_FOLDER);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(BILL_FOLDER + "bill_" + bill.getBillId() + ".txt"))) {
            writer.println("========== HOSPITAL BILL ==========");
            writer.println("Bill ID       : " + bill.getBillId());
            writer.println("Patient ID    : " + bill.getPatientId());
            writer.println("Date          : " + bill.getBillDate());
            writer.println("------------------------------------");
            writer.printf("Consultation Fee : %.2f%n", bill.getConsultationFee());
            writer.printf("Medicine Charges : %.2f%n", bill.getMedicineCharges());
            writer.printf("Room Charges     : %.2f%n", bill.getRoomCharges());
            writer.printf("Test Charges     : %.2f%n", bill.getTestCharges());
            writer.println("------------------------------------");
            writer.printf("Sub Total        : %.2f%n", bill.getSubTotal());
            writer.printf("GST (%.1f%%)      : %.2f%n", bill.getGstPercent(), bill.getGstAmount());
            writer.printf("TOTAL AMOUNT     : %.2f%n", bill.getTotalAmount());
            writer.println("Status           : " + bill.getStatus());
            writer.println("====================================");
        }
    }

    private Bill mapRow(ResultSet rs) throws SQLException {
        return new Bill(
                rs.getInt("bill_id"),
                rs.getInt("patient_id"),
                rs.getDouble("consultation_fee"),
                rs.getDouble("medicine_charges"),
                rs.getDouble("room_charges"),
                rs.getDouble("test_charges"),
                rs.getDouble("gst_percent"),
                rs.getDate("bill_date").toLocalDate(),
                rs.getString("status")
        );
    }
}
