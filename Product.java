import java.util.Objects;

/**
 * Represents a product in the warehouse inventory system.
 * This class follows proper encapsulation principles with private fields
 * and controlled access through getters and setters.
 */
public class Product {
    private final String productId;
    private final String name;
    private int quantity;
    private final int reorderThreshold;

    /**
     * Creates a new Product with the specified attributes.
     *
     * @param productId The unique identifier for the product
     * @param name The name of the product
     * @param quantity The initial quantity in stock
     * @param reorderThreshold The minimum quantity before triggering restock alert
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public Product(String productId, String name, int quantity, int reorderThreshold) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be null or empty");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (reorderThreshold < 0) {
            throw new IllegalArgumentException("Reorder threshold cannot be negative");
        }

        this.productId = productId;
        this.name = name;
        this.quantity = quantity;
        this.reorderThreshold = reorderThreshold;
    }

    /**
     * Gets the product ID.
     *
     * @return The product ID
     */
    public String getProductId() {
        return productId;
    }

    /**
     * Gets the product name.
     *
     * @return The product name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the current quantity in stock.
     *
     * @return The current quantity
     */
    public synchronized int getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity (used internally by warehouse operations).
     *
     * @param quantity The new quantity
     * @throws IllegalArgumentException if quantity is negative
     */
    synchronized void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
    }

    /**
     * Gets the reorder threshold.
     *
     * @return The reorder threshold
     */
    public int getReorderThreshold() {
        return reorderThreshold;
    }

    /**
     * Checks if the product is below the reorder threshold.
     *
     * @return true if quantity is below threshold, false otherwise
     */
    public synchronized boolean isBelowThreshold() {
        return quantity < reorderThreshold;
    }

    /**
     * Increases the quantity by the specified amount.
     *
     * @param amount The amount to add
     * @throws IllegalArgumentException if amount is negative or zero
     */
    synchronized void increaseQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.quantity += amount;
    }

    /**
     * Decreases the quantity by the specified amount.
     *
     * @param amount The amount to subtract
     * @return true if successful, false if insufficient stock
     */
    synchronized boolean decreaseQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (this.quantity < amount) {
            return false;
        }
        this.quantity -= amount;
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(productId, product.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return String.format("Product{id='%s', name='%s', quantity=%d, threshold=%d}",
                           productId, name, quantity, reorderThreshold);
    }

    /**
     * Creates a string representation suitable for file persistence.
     *
     * @return CSV format string
     */
    public String toCSV() {
        return String.format("%s,%s,%d,%d", productId, name, quantity, reorderThreshold);
    }

    /**
     * Creates a Product from a CSV string.
     *
     * @param csv The CSV string
     * @return A new Product instance
     */
    public static Product fromCSV(String csv) {
        String[] parts = csv.split(",");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid CSV format");
        }
        return new Product(parts[0], parts[1],
                         Integer.parseInt(parts[2]),
                         Integer.parseInt(parts[3]));
    }
}
