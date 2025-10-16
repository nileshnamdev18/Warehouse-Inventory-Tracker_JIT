import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Main warehouse class that manages inventory operations.
 * Thread-safe implementation supporting concurrent access.
 * Implements the Subject in the Observer pattern.
 */
public class Warehouse {
    private final String warehouseId;
    private final String location;
    private final Map<String, Product> inventory;
    private final List<StockObserver> observers;
    private final ReentrantReadWriteLock lock;

    /**
     * Creates a new Warehouse with the specified ID and location.
     *
     * @param warehouseId The unique warehouse identifier
     * @param location The warehouse location
     */
    public Warehouse(String warehouseId, String location) {
        if (warehouseId == null || warehouseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Warehouse ID cannot be null or empty");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be null or empty");
        }

        this.warehouseId = warehouseId;
        this.location = location;
        this.inventory = new ConcurrentHashMap<>();
        this.observers = new CopyOnWriteArrayList<>();
        this.lock = new ReentrantReadWriteLock(true); // Fair lock
    }

    /**
     * Gets the warehouse ID.
     *
     * @return The warehouse ID
     */
    public String getWarehouseId() {
        return warehouseId;
    }

    /**
     * Gets the warehouse location.
     *
     * @return The location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Registers an observer to receive stock notifications.
     *
     * @param observer The observer to register
     */
    public void registerObserver(StockObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }
        observers.add(observer);
    }

    /**
     * Unregisters an observer.
     *
     * @param observer The observer to unregister
     */
    public void unregisterObserver(StockObserver observer) {
        observers.remove(observer);
    }

    /**
     * Adds a new product to the warehouse inventory.
     *
     * @param product The product to add
     * @throws IllegalArgumentException if product already exists
     */
    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        lock.writeLock().lock();
        try {
            if (inventory.containsKey(product.getProductId())) {
                throw new IllegalArgumentException(
                    "Product with ID '" + product.getProductId() + "' already exists");
            }
            inventory.put(product.getProductId(), product);
            notifyProductAdded(product);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Receives a shipment, increasing the stock for a product.
     *
     * @param productId The product ID
     * @param quantity The quantity to add
     * @throws ProductNotFoundException if product is not found
     * @throws IllegalArgumentException if quantity is invalid
     */
    public void receiveShipment(String productId, int quantity)
            throws ProductNotFoundException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        lock.writeLock().lock();
        try {
            Product product = getProductOrThrow(productId);
            product.increaseQuantity(quantity);
            notifyShipmentReceived(product, quantity);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Fulfills an order, decreasing the stock for a product.
     *
     * @param productId The product ID
     * @param quantity The quantity to fulfill
     * @throws ProductNotFoundException if product is not found
     * @throws InsufficientStockException if insufficient stock is available
     */
    public void fulfillOrder(String productId, int quantity)
            throws ProductNotFoundException, InsufficientStockException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        lock.writeLock().lock();
        try {
            Product product = getProductOrThrow(productId);

            if (product.getQuantity() < quantity) {
                throw new InsufficientStockException(
                    productId, quantity, product.getQuantity());
            }

            product.decreaseQuantity(quantity);
            notifyOrderFulfilled(product, quantity);

            // Check if stock fell below threshold
            if (product.isBelowThreshold()) {
                notifyLowStock(product);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Gets a product by ID.
     *
     * @param productId The product ID
     * @return The product, or null if not found
     */
    public Product getProduct(String productId) {
        lock.readLock().lock();
        try {
            return inventory.get(productId);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Gets all products in the warehouse.
     *
     * @return An unmodifiable collection of all products
     */
    public Collection<Product> getAllProducts() {
        lock.readLock().lock();
        try {
            return Collections.unmodifiableCollection(new ArrayList<>(inventory.values()));
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Gets products that are below their reorder threshold.
     *
     * @return List of products with low stock
     */
    public List<Product> getLowStockProducts() {
        lock.readLock().lock();
        try {
            List<Product> lowStock = new ArrayList<>();
            for (Product product : inventory.values()) {
                if (product.isBelowThreshold()) {
                    lowStock.add(product);
                }
            }
            return lowStock;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Gets the total number of products in the warehouse.
     *
     * @return The product count
     */
    public int getProductCount() {
        lock.readLock().lock();
        try {
            return inventory.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Removes a product from the warehouse.
     *
     * @param productId The product ID
     * @return true if removed, false if not found
     */
    public boolean removeProduct(String productId) {
        lock.writeLock().lock();
        try {
            return inventory.remove(productId) != null;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Helper method to get a product or throw an exception.
     *
     * @param productId The product ID
     * @return The product
     * @throws ProductNotFoundException if product is not found
     */
    private Product getProductOrThrow(String productId) throws ProductNotFoundException {
        Product product = inventory.get(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId);
        }
        return product;
    }

    // Observer notification methods

    private void notifyLowStock(Product product) {
        for (StockObserver observer : observers) {
            observer.onLowStock(product);
        }
    }

    private void notifyShipmentReceived(Product product, int quantity) {
        for (StockObserver observer : observers) {
            observer.onShipmentReceived(product, quantity);
        }
    }

    private void notifyOrderFulfilled(Product product, int quantity) {
        for (StockObserver observer : observers) {
            observer.onOrderFulfilled(product, quantity);
        }
    }

    private void notifyProductAdded(Product product) {
        for (StockObserver observer : observers) {
            observer.onProductAdded(product);
        }
    }

    @Override
    public String toString() {
        return String.format("Warehouse{id='%s', location='%s', products=%d}",
                           warehouseId, location, inventory.size());
    }
}
