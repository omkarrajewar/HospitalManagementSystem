 package main;

import exception.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;
import model.*;
import service.*;
import util.Menu;
import util.Validation;

/**
 * Entry point for the console version of the Hospital Management System.
 * Demonstrates the full layered architecture: main -> service -> dao -> util/model.
 */
public class HospitalManagement {

    private static final Scanner sc = new Scanner(System.in);

    private static final PatientService patientService = new PatientService();
    private static final DoctorService doctorService = new DoctorService();
    private static final AppointmentService appointmentService = new AppointmentService();
    private static final MedicineService medicineService = new MedicineService();
    private static final BillingService billingService = new BillingService();

    public static void main(String[] args) {
        Menu.printHeader("Welcome to Hospital Management System");
        if (!login()) {
            System.out.println("Too many failed attempts. Exiting.");
            return;
        }

        boolean running = true;
        while (running) {
            Menu.printMainMenu();
            int choice = readInt();
            switch (choice) {
                case 1 -> patientMenu();
                case 2 -> doctorMenu();
                case 3 -> appointmentMenu();
                case 4 -> medicineMenu();
                case 5 -> billingMenu();
                case 6 -> reportsMenu();
                case 0 -> running = false;
                default -> System.out.println("Invalid option, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    // ---------------------------------------------------------------- LOGIN
    private static boolean login() {
        // Demo hard-coded credentials; real implementation should check the 'login' / 'staff' table.
        String validUser = "admin";
        String validPass = "admin123";
        int attempts = 0;
        while (attempts < 3) {
            System.out.print("Username: ");
            String user = sc.nextLine();
            System.out.print("Password: ");
            String pass = sc.nextLine();
            if (validUser.equals(user) && validPass.equals(pass)) {
                System.out.println("Login successful! Welcome, " + user + ".");
                return true;
            }
            attempts++;
            System.out.println("Invalid credentials. Attempts left: " + (3 - attempts));
        }
        return false;
    }

    // -------------------------------------------------------------- PATIENT
    private static void patientMenu() {
        boolean back = false;
        while (!back) {
            Menu.printCrudMenu("Patient");
            switch (readInt()) {
                case 1 -> addPatient();
                case 2 -> updatePatient();
                case 3 -> deletePatient();
                case 4 -> searchPatient();
                case 5 -> viewAllPatients();
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void addPatient() {
        try {
            System.out.print("Patient ID: ");
            int id = readInt();
            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Age: ");
            int age = readInt();
            System.out.print("Gender: ");
            String gender = sc.nextLine();
            System.out.print("Blood Group: ");
            String bloodGroup = sc.nextLine();
            System.out.print("Phone: ");
            String phone = sc.nextLine();
            if (!Validation.isValidPhone(phone)) {
                System.out.println("Warning: phone number format looks invalid, saving anyway.");
            }
            System.out.print("Address: ");
            String address = sc.nextLine();
            System.out.print("Disease: ");
            String disease = sc.nextLine();
            System.out.print("Doctor Assigned ID: ");
            int doctorId = readInt();

            Patient p = new Patient(id, name, age, gender, bloodGroup, phone, address, disease, doctorId);
            patientService.addPatient(p);
            System.out.println("Patient added successfully.");
        } catch (InvalidAgeException | DuplicatePatientException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void updatePatient() {
        try {
            System.out.print("Patient ID to update: ");
            int id = readInt();
            Patient existing = patientService.getPatientById(id);
            System.out.println("Current: " + existing);

            System.out.print("New Name (" + existing.getName() + "): ");
            String name = sc.nextLine();
            System.out.print("New Age (" + existing.getAge() + "): ");
            String ageStr = sc.nextLine();

            if (!name.isBlank()) existing.setName(name);
            if (!ageStr.isBlank()) existing.setAge(Integer.parseInt(ageStr));

            patientService.updatePatient(existing);
            System.out.println("Patient updated successfully.");
        } catch (PatientNotFoundException | InvalidAgeException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void deletePatient() {
        try {
            System.out.print("Patient ID to delete: ");
            int id = readInt();
            patientService.deletePatient(id);
            System.out.println("Patient deleted successfully.");
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void searchPatient() {
        try {
            System.out.print("Enter name to search: ");
            String name = sc.nextLine();
            List<Patient> results = patientService.searchByName(name);
            if (results.isEmpty()) {
                System.out.println("No patients found.");
            } else {
                results.forEach(System.out::println);
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void viewAllPatients() {
        try {
            List<Patient> patients = patientService.getAllPatientsSorted();
            patients.forEach(System.out::println);
            System.out.println("Total patients: " + patients.size());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // --------------------------------------------------------------- DOCTOR
    private static void doctorMenu() {
        boolean back = false;
        while (!back) {
            Menu.printCrudMenu("Doctor");
            switch (readInt()) {
                case 1 -> addDoctor();
                case 2 -> updateDoctor();
                case 3 -> deleteDoctor();
                case 4 -> searchDoctor();
                case 5 -> viewAllDoctors();
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void addDoctor() {
        try {
            System.out.print("Doctor ID: ");
            int id = readInt();
            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Age: ");
            int age = readInt();
            System.out.print("Gender: ");
            String gender = sc.nextLine();
            System.out.print("Contact Number: ");
            String contact = sc.nextLine();
            System.out.print("Specialization: ");
            String spec = sc.nextLine();
            System.out.print("Experience (years): ");
            int exp = readInt();
            System.out.print("Consultation Fee: ");
            double fee = readDouble();
            System.out.print("Available Time: ");
            String time = sc.nextLine();

            Doctor d = new Doctor(id, name, age, gender, contact, spec, exp, fee, time);
            doctorService.addDoctor(d);
            System.out.println("Doctor added successfully.");
        } catch (InvalidAgeException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void updateDoctor() {
        try {
            System.out.print("Doctor ID to update: ");
            int id = readInt();
            Doctor existing = doctorService.getDoctorById(id);
            System.out.println("Current: " + existing);

            System.out.print("New Consultation Fee (" + existing.getConsultationFee() + "): ");
            String feeStr = sc.nextLine();
            if (!feeStr.isBlank()) existing.setConsultationFee(Double.parseDouble(feeStr));

            doctorService.updateDoctor(existing);
            System.out.println("Doctor updated successfully.");
        } catch (DoctorNotFoundException | InvalidAgeException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void deleteDoctor() {
        try {
            System.out.print("Doctor ID to delete: ");
            int id = readInt();
            doctorService.deleteDoctor(id);
            System.out.println("Doctor deleted successfully.");
        } catch (DoctorNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void searchDoctor() {
        try {
            System.out.print("Enter name to search: ");
            String name = sc.nextLine();
            List<Doctor> results = doctorService.searchByName(name);
            if (results.isEmpty()) {
                System.out.println("No doctors found.");
            } else {
                results.forEach(System.out::println);
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void viewAllDoctors() {
        try {
            doctorService.getDoctorsByExperience().forEach(System.out::println);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------- APPOINTMENT
    private static void appointmentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Appointment Menu ---");
            System.out.println("1. Book Appointment");
            System.out.println("2. Update Appointment");
            System.out.println("3. Cancel Appointment");
            System.out.println("4. Search by Patient ID");
            System.out.println("5. View All Appointments");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");
            switch (readInt()) {
                case 1 -> bookAppointment();
                case 2 -> updateAppointment();
                case 3 -> cancelAppointment();
                case 4 -> searchAppointmentsByPatient();
                case 5 -> viewAllAppointments();
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void bookAppointment() {
        try {
            System.out.print("Appointment ID: ");
            int id = readInt();
            System.out.print("Patient ID: ");
            int patientId = readInt();
            System.out.print("Doctor ID: ");
            int doctorId = readInt();
            System.out.print("Date (yyyy-mm-dd): ");
            LocalDate date = LocalDate.parse(sc.nextLine());
            System.out.print("Time (HH:mm): ");
            LocalTime time = LocalTime.parse(sc.nextLine());

            Appointment a = new Appointment(id, patientId, doctorId, date, time, "SCHEDULED");
            appointmentService.bookAppointment(a);
            System.out.println("Appointment booked successfully.");
        } catch (AppointmentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void updateAppointment() {
        try {
            System.out.print("Appointment ID: ");
            int id = readInt();
            System.out.print("Patient ID: ");
            int patientId = readInt();
            System.out.print("Doctor ID: ");
            int doctorId = readInt();
            System.out.print("Date (yyyy-mm-dd): ");
            LocalDate date = LocalDate.parse(sc.nextLine());
            System.out.print("Time (HH:mm): ");
            LocalTime time = LocalTime.parse(sc.nextLine());
            System.out.print("Status (SCHEDULED/COMPLETED/CANCELLED): ");
            String status = sc.nextLine();

            Appointment a = new Appointment(id, patientId, doctorId, date, time, status);
            appointmentService.updateAppointment(a);
            System.out.println("Appointment updated successfully.");
        } catch (AppointmentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void cancelAppointment() {
        try {
            System.out.print("Appointment ID to cancel: ");
            int id = readInt();
            appointmentService.cancelAppointment(id);
            System.out.println("Appointment cancelled.");
        } catch (AppointmentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void searchAppointmentsByPatient() {
        try {
            System.out.print("Patient ID: ");
            int id = readInt();
            List<Appointment> list = appointmentService.searchByPatientId(id);
            list.forEach(System.out::println);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void viewAllAppointments() {
        try {
            appointmentService.getAllAppointments().forEach(System.out::println);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------- MEDICINE
    private static void medicineMenu() {
        boolean back = false;
        while (!back) {
            Menu.printCrudMenu("Medicine");
            switch (readInt()) {
                case 1 -> addMedicine();
                case 2 -> updateStock();
                case 3 -> deleteMedicine();
                case 4 -> searchMedicine();
                case 5 -> viewAllMedicines();
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void addMedicine() {
        try {
            System.out.print("Medicine ID: ");
            int id = readInt();
            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Company: ");
            String company = sc.nextLine();
            System.out.print("Price: ");
            double price = readDouble();
            System.out.print("Quantity: ");
            int qty = readInt();
            System.out.print("Expiry Date (yyyy-mm-dd): ");
            LocalDate expiry = LocalDate.parse(sc.nextLine());

            Medicine m = new Medicine(id, name, company, price, qty, expiry);
            medicineService.addMedicine(m);
            System.out.println("Medicine added successfully.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void updateStock() {
        try {
            System.out.print("Medicine ID: ");
            int id = readInt();
            System.out.print("New Quantity: ");
            int qty = readInt();
            medicineService.updateStock(id, qty);
            System.out.println("Stock updated.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void deleteMedicine() {
        try {
            System.out.print("Medicine ID to delete: ");
            int id = readInt();
            medicineService.deleteMedicine(id);
            System.out.println("Medicine deleted.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void searchMedicine() {
        try {
            System.out.print("Enter name to search: ");
            String name = sc.nextLine();
            medicineService.searchByName(name).forEach(System.out::println);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void viewAllMedicines() {
        try {
            medicineService.getAllMedicines().forEach(System.out::println);
            System.out.println("\n-- Low Stock Alerts --");
            List<Medicine> low = medicineService.getLowStockAlerts();
            if (low.isEmpty()) {
                System.out.println("None. Stock levels are healthy.");
            } else {
                low.forEach(m -> System.out.println("LOW STOCK: " + m));
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------- BILLING
    private static void billingMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Billing Menu ---");
            System.out.println("1. Generate Bill");
            System.out.println("2. Mark Bill as Paid");
            System.out.println("3. View All Bills");
            System.out.println("4. View Pending Bills");
            System.out.println("0. Back");
            System.out.print("Choose an option: ");
            switch (readInt()) {
                case 1 -> generateBill();
                case 2 -> markBillPaid();
                case 3 -> viewAllBills();
                case 4 -> viewPendingBills();
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void generateBill() {
        try {
            System.out.print("Bill ID: ");
            int id = readInt();
            System.out.print("Patient ID: ");
            int patientId = readInt();
            System.out.print("Consultation Fee: ");
            double consult = readDouble();
            System.out.print("Medicine Charges: ");
            double medicine = readDouble();
            System.out.print("Room Charges: ");
            double room = readDouble();
            System.out.print("Test Charges: ");
            double test = readDouble();

            Bill bill = new Bill(id, patientId, consult, medicine, room, test, 18.0, LocalDate.now(), "PENDING");
            billingService.generateBill(bill);
            System.out.printf("Bill generated. Total Amount: %.2f%n", bill.getTotalAmount());
            System.out.println("Printable receipt saved to reports/bills/bill_" + id + ".txt");
        } catch (SQLException | java.io.IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void markBillPaid() {
        try {
            System.out.print("Bill ID: ");
            int id = readInt();
            billingService.markAsPaid(id);
            System.out.println("Bill marked as paid.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void viewAllBills() {
        try {
            billingService.getAllBills().forEach(System.out::println);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void viewPendingBills() {
        try {
            billingService.getPendingBills().forEach(System.out::println);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------- REPORTS
    private static void reportsMenu() {
        try {
            Menu.printHeader("Hospital Reports");
            System.out.println("Total Patients      : " + patientService.countPatients());
            System.out.println("Total Doctors       : " + doctorService.countDoctors());
            System.out.println("Today's Appointments : " + appointmentService.getTodaysAppointments().size());
            System.out.println("Total Revenue (paid): " + billingService.getTotalRevenue());
            System.out.println("Pending Bills       : " + billingService.getPendingBills().size());
            System.out.println("Low Stock Medicines : " + medicineService.getLowStockAlerts().size());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------- HELPERS
    private static int readInt() {
        while (true) {
            try {
                String line = sc.nextLine();
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            try {
                String line = sc.nextLine();
                return Double.parseDouble(line.trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
