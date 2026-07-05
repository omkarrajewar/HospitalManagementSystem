package model;

import java.time.LocalDate;

public class Bill {

    private int billId;
    private int patientId;
    private double consultationFee;
    private double medicineCharges;
    private double roomCharges;
    private double testCharges;
    private double gstPercent;
    private LocalDate billDate;
    private String status; // PAID / PENDING

    public Bill() {
    }

    public Bill(int billId, int patientId, double consultationFee, double medicineCharges,
                double roomCharges, double testCharges, double gstPercent, LocalDate billDate, String status) {
        this.billId = billId;
        this.patientId = patientId;
        this.consultationFee = consultationFee;
        this.medicineCharges = medicineCharges;
        this.roomCharges = roomCharges;
        this.testCharges = testCharges;
        this.gstPercent = gstPercent;
        this.billDate = billDate;
        this.status = status;
    }

    public double getSubTotal() {
        return consultationFee + medicineCharges + roomCharges + testCharges;
    }

    public double getGstAmount() {
        return getSubTotal() * (gstPercent / 100.0);
    }

    public double getTotalAmount() {
        return getSubTotal() + getGstAmount();
    }

    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public double getMedicineCharges() {
        return medicineCharges;
    }

    public void setMedicineCharges(double medicineCharges) {
        this.medicineCharges = medicineCharges;
    }

    public double getRoomCharges() {
        return roomCharges;
    }

    public void setRoomCharges(double roomCharges) {
        this.roomCharges = roomCharges;
    }

    public double getTestCharges() {
        return testCharges;
    }

    public void setTestCharges(double testCharges) {
        this.testCharges = testCharges;
    }

    public double getGstPercent() {
        return gstPercent;
    }

    public void setGstPercent(double gstPercent) {
        this.gstPercent = gstPercent;
    }

    public LocalDate getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDate billDate) {
        this.billDate = billDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format(
                "BillId=%d, PatientId=%d, Consultation=%.2f, Medicine=%.2f, Room=%.2f, Test=%.2f, GST=%.2f%%, Total=%.2f, Date=%s, Status=%s",
                billId, patientId, consultationFee, medicineCharges, roomCharges, testCharges, gstPercent,
                getTotalAmount(), billDate, status);
    }
}
