package util;

/**
 * Console menu / banner helpers to keep HospitalManagement.java clean.
 */
public class Menu {

    private Menu() {
    }

    public static void printMainMenu() {
        System.out.println("\n===== HOSPITAL MANAGEMENT SYSTEM =====");
        System.out.println("1. Patient Management");
        System.out.println("2. Doctor Management");
        System.out.println("3. Appointment Management");
        System.out.println("4. Medicine Management");
        System.out.println("5. Billing");
        System.out.println("6. Reports");
        System.out.println("0. Logout / Exit");
        System.out.print("Choose an option: ");
    }

    public static void printCrudMenu(String entity) {
        System.out.println("\n--- " + entity + " Menu ---");
        System.out.println("1. Add " + entity);
        System.out.println("2. Update " + entity);
        System.out.println("3. Delete " + entity);
        System.out.println("4. Search " + entity);
        System.out.println("5. View All " + entity + "s");
        System.out.println("0. Back");
        System.out.print("Choose an option: ");
    }

    public static void printHeader(String title) {
        System.out.println("\n============================================");
        System.out.println(title);
        System.out.println("============================================");
    }
}
