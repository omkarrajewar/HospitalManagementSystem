package model;

import java.time.LocalDate;

public class Medicine {

    private int medicineId;
    private String name;
    private String company;
    private double price;
    private int quantity;
    private LocalDate expiryDate;

    public Medicine() {
    }

    public Medicine(int medicineId, String name, String company, double price, int quantity, LocalDate expiryDate) {
        this.medicineId = medicineId;
        this.name = name;
        this.company = company;
        this.price = price;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public int getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(int medicineId) {
        this.medicineId = medicineId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isLowStock() {
        return quantity < 10;
    }

    @Override
    public String toString() {
        return "MedicineId=" + medicineId + ", Name=" + name + ", Company=" + company
                + ", Price=" + price + ", Qty=" + quantity + ", Expiry=" + expiryDate;
    }
}
