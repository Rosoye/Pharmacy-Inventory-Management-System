import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class PharmacyApp {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static Scanner scanner = new Scanner(System.in);
    private static Inventory inventory = new Inventory();

    public static void main(String[] args) {
        loadSampleData();
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║   PHARMACY INVENTORY MANAGEMENT SYSTEM  ║");
        System.out.println("║            Crazy Labs © 2025            ║");
        System.out.println("╚══════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            System.out.println();

            switch (choice) {
                case 1 -> inventory.displayAll();
                case 2 -> addMedicine();
                case 3 -> removeMedicine();
                case 4 -> restockMedicine();
                case 5 -> dispenseMedicine();
                case 6 -> searchMedicine();
                case 7 -> inventory.showAllAlerts();
                case 8 -> inventory.showStockAlerts();
                case 9 -> inventory.showExpiryAlerts();
                case 0 -> {
                    System.out.println("Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
        scanner.close();
    }

    // ─────────────────────────────────────────
    //  MENU
    // ─────────────────────────────────────────

    private static void printMenu() {
        System.out.println("\n─────────────────────────────────");
        System.out.println("  MENU");
        System.out.println("─────────────────────────────────");
        System.out.println("  1. View all medicines");
        System.out.println("  2. Add new medicine");
        System.out.println("  3. Remove medicine");
        System.out.println("  4. Restock medicine");
        System.out.println("  5. Dispense medicine");
        System.out.println("  6. Search medicine");
        System.out.println("  7. View ALL alerts");
        System.out.println("  8. View low stock alerts");
        System.out.println("  9. View expiry alerts");
        System.out.println("  0. Exit");
        System.out.println("─────────────────────────────────");
    }

    // ─────────────────────────────────────────
    //  ADD
    // ─────────────────────────────────────────

    private static void addMedicine() {
        System.out.println("--- ADD NEW MEDICINE ---");
        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Category (e.g. Antibiotic, Painkiller): ");
        String category = scanner.nextLine().trim();

        int quantity = readInt("Quantity: ");
        double price = readDouble("Price per unit (N): ");
        LocalDate expiry = readDate("Expiry date (dd/MM/yyyy): ");

        try {
            Medicine m = new Medicine(name, category, quantity, price, expiry);
            inventory.addMedicine(m);
        } catch (IllegalArgumentException e) {
            System.out.println("✘ Error: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────
    //  REMOVE
    // ─────────────────────────────────────────

    private static void removeMedicine() {
        System.out.print("Enter medicine name to remove: ");
        String name = scanner.nextLine().trim();
        inventory.removeMedicine(name);
    }

    // ─────────────────────────────────────────
    //  RESTOCK
    // ─────────────────────────────────────────

    private static void restockMedicine() {
        System.out.print("Enter medicine name to restock: ");
        String name = scanner.nextLine().trim();
        Medicine m = inventory.findByName(name);
        if (m == null) {
            System.out.println("✘ Medicine not found.");
            return;
        }
        int amount = readInt("Amount to add: ");
        try {
            m.restock(amount);
            System.out.printf("✔ %s restocked. New quantity: %d%n", m.getName(), m.getQuantity());
        } catch (IllegalArgumentException e) {
            System.out.println("✘ " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────
    //  DISPENSE
    // ─────────────────────────────────────────

    private static void dispenseMedicine() {
        System.out.print("Enter medicine name to dispense: ");
        String name = scanner.nextLine().trim();
        Medicine m = inventory.findByName(name);
        if (m == null) {
            System.out.println("✘ Medicine not found.");
            return;
        }
        if (m.isExpired()) {
            System.out.println("✘ Cannot dispense expired medicine: " + m.getName());
            return;
        }
        int amount = readInt("Amount to dispense: ");
        try {
            m.dispense(amount);
            System.out.printf("✔ Dispensed %d unit(s) of %s. Remaining: %d%n",
                    amount, m.getName(), m.getQuantity());
            if (m.isLowStock()) {
                System.out.println("⚠ Warning: Stock is now low for " + m.getName());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("✘ " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────
    //  SEARCH
    // ─────────────────────────────────────────

    private static void searchMedicine() {
        System.out.print("Enter medicine name to search: ");
        String name = scanner.nextLine().trim();
        Medicine m = inventory.findByName(name);
        if (m == null) {
            System.out.println("✘ Medicine not found: " + name);
        } else {
            System.out.println("\n" + "=".repeat(85));
            System.out.println(m);
            System.out.println("=".repeat(85));
            if (m.isExpired()) System.out.println("⚠ Status: EXPIRED");
            else if (m.isExpiringSoon()) System.out.printf("⚠ Status: Expiring in %d day(s)%n", m.daysUntilExpiry());
            else System.out.println("✔ Status: OK");
        }
    }

    // ─────────────────────────────────────────
    //  INPUT HELPERS
    // ─────────────────────────────────────────

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(scanner.nextLine().trim(), DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use dd/MM/yyyy.");
            }
        }
    }

    // ─────────────────────────────────────────
    //  SAMPLE DATA (for demo/testing)
    // ─────────────────────────────────────────

    private static void loadSampleData() {
        inventory.addMedicine(new Medicine("Paracetamol",   "Painkiller",  120, 50.0,  LocalDate.now().plusDays(180)));
        inventory.addMedicine(new Medicine("Amoxicillin",   "Antibiotic",   8,  350.0, LocalDate.now().plusDays(20)));  // expiring soon + low
        inventory.addMedicine(new Medicine("Ibuprofen",     "Painkiller",   5,  120.0, LocalDate.now().plusDays(90)));  // low stock
        inventory.addMedicine(new Medicine("Metformin",     "Antidiabetic", 60, 200.0, LocalDate.now().plusDays(365)));
        inventory.addMedicine(new Medicine("Chloroquine",   "Antimalarial", 45, 180.0, LocalDate.now().minusDays(10))); // expired!
        inventory.addMedicine(new Medicine("Lisinopril",    "Antihypert.",  30, 250.0, LocalDate.now().plusDays(15)));  // expiring soon
    }
}
