import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Medicine {
    private String name;
    private String category;
    private int quantity;
    private double pricePerUnit;
    private LocalDate expiryDate;

    private static final int LOW_STOCK_THRESHOLD = 10;
    private static final int EXPIRY_WARNING_DAYS = 30;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Medicine(String name, String category, int quantity, double pricePerUnit, LocalDate expiryDate) {
        this.name = name;
        this.category = category;
        this.quantity = quantity;
        this.pricePerUnit = pricePerUnit;
        this.expiryDate = expiryDate;
    }

    // --- Stock checks ---

    public boolean isLowStock() {
        return quantity <= LOW_STOCK_THRESHOLD;
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    public boolean isExpiringSoon() {
        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
        return daysLeft > 0 && daysLeft <= EXPIRY_WARNING_DAYS;
    }

    public long daysUntilExpiry() {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    // --- Inventory operations ---

    public void restock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Restock amount must be positive.");
        this.quantity += amount;
    }

    public void dispense(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Dispense amount must be positive.");
        if (amount > quantity) throw new IllegalArgumentException("Insufficient stock for " + name + ".");
        this.quantity -= amount;
    }

    // --- Getters & Setters ---

    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public double getPricePerUnit() { return pricePerUnit; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate date) { this.expiryDate = date; }
    public void setPricePerUnit(double price) { this.pricePerUnit = price; }

    @Override
    public String toString() {
        String status = isExpired() ? " [EXPIRED]" : isExpiringSoon() ? " [EXPIRING SOON]" : "";
        String stockStatus = isLowStock() ? " [LOW STOCK]" : "";
        return String.format("%-20s | %-12s | Qty: %4d%s | Price: N%.2f | Expiry: %s%s",
                name, category, quantity, stockStatus, pricePerUnit,
                expiryDate.format(DATE_FORMAT), status);
    }
}
