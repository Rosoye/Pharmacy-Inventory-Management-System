import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private List<Medicine> medicines;

    public Inventory() {
        this.medicines = new ArrayList<>();
    }

    // --- Add / Remove ---

    public void addMedicine(Medicine medicine) {
        if (findByName(medicine.getName()) != null) {
            throw new IllegalArgumentException("Medicine '" + medicine.getName() + "' already exists. Use restock instead.");
        }
        medicines.add(medicine);
        System.out.println("✔ Added: " + medicine.getName());
    }

    public boolean removeMedicine(String name) {
        Medicine m = findByName(name);
        if (m != null) {
            medicines.remove(m);
            System.out.println("✔ Removed: " + name);
            return true;
        }
        System.out.println("✘ Medicine not found: " + name);
        return false;
    }

    // --- Search ---

    public Medicine findByName(String name) {
        for (Medicine m : medicines) {
            if (m.getName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    // --- Display all ---

    public void displayAll() {
        if (medicines.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }
        System.out.println("\n" + "=".repeat(85));
        System.out.printf("%-20s | %-12s | %-14s | %-12s | %s%n",
                "Name", "Category", "Quantity", "Price (N)", "Expiry Date");
        System.out.println("=".repeat(85));
        for (Medicine m : medicines) {
            System.out.println(m);
        }
        System.out.println("=".repeat(85));
        System.out.println("Total medicines: " + medicines.size());
    }

    // --- Alerts ---

    public void showStockAlerts() {
        System.out.println("\n--- LOW STOCK ALERTS ---");
        boolean found = false;
        for (Medicine m : medicines) {
            if (m.isLowStock() && !m.isExpired()) {
                System.out.printf("⚠ LOW STOCK: %-20s | Only %d unit(s) left%n", m.getName(), m.getQuantity());
                found = true;
            }
        }
        if (!found) System.out.println("All medicines have sufficient stock.");
    }

    public void showExpiryAlerts() {
        System.out.println("\n--- EXPIRY ALERTS ---");
        boolean foundExpired = false;
        boolean foundSoon = false;

        for (Medicine m : medicines) {
            if (m.isExpired()) {
                System.out.printf("✘ EXPIRED:        %-20s | Expired on %s%n",
                        m.getName(), m.getExpiryDate());
                foundExpired = true;
            } else if (m.isExpiringSoon()) {
                System.out.printf("⚠ EXPIRING SOON:  %-20s | %d day(s) left (Expires: %s)%n",
                        m.getName(), m.daysUntilExpiry(), m.getExpiryDate());
                foundSoon = true;
            }
        }

        if (!foundExpired && !foundSoon) {
            System.out.println("No expiry issues found.");
        }
    }

    public void showAllAlerts() {
        showStockAlerts();
        showExpiryAlerts();
    }

    // --- Getters ---
    public List<Medicine> getMedicines() { return medicines; }
    public int size() { return medicines.size(); }
}
