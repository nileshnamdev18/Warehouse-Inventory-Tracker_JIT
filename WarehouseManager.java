import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages multiple warehouses in a distributed system.
 * Implements the bonus feature of multi-warehouse support.
 */
public class WarehouseManager {
    private final Map<String, Warehouse> warehouses;
    private final List<StockObserver> globalObservers;

    /**
     * Creates a new WarehouseManager.
     */
    public WarehouseManager() {
        this.warehouses = new ConcurrentHashMap<>();
        this.globalObservers = new ArrayList<>();
    }

    /**
     * Registers a global observer that receives notifications from all warehouses.
     *
     * @param observer The observer to register
     */
    public void registerGlobalObserver(StockObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }
        globalObservers.add(observer);
        // Register with all existing warehouses
        for (Warehouse warehouse : warehouses.values()) {
            warehouse.registerObserver(observer);
        }
    }

    /**
     * Creates and adds a new warehouse.
     *
     * @param warehouseId The warehouse ID
     * @param location The warehouse location
     * @return The created warehouse
     * @throws IllegalArgumentException if warehouse already exists
     */
    public Warehouse createWarehouse(String warehouseId, String location) {
        if (warehouses.containsKey(warehouseId)) {
            throw new IllegalArgumentException(
                "Warehouse with ID '" + warehouseId + "' already exists");
        }

        Warehouse warehouse = new Warehouse(warehouseId, location);

        // Register all global observers with this warehouse
        for (StockObserver observer : globalObservers) {
            warehouse.registerObserver(observer);
        }

        warehouses.put(warehouseId, warehouse);
        return warehouse;
    }

    /**
     * Adds an existing warehouse to the manager.
     *
     * @param warehouse The warehouse to add
     */
    public void addWarehouse(Warehouse warehouse) {
        if (warehouse == null) {
            throw new IllegalArgumentException("Warehouse cannot be null");
        }
        if (warehouses.containsKey(warehouse.getWarehouseId())) {
            throw new IllegalArgumentException(
                "Warehouse with ID '" + warehouse.getWarehouseId() + "' already exists");
        }

        // Register all global observers with this warehouse
        for (StockObserver observer : globalObservers) {
            warehouse.registerObserver(observer);
        }

        warehouses.put(warehouse.getWarehouseId(), warehouse);
    }

    /**
     * Gets a warehouse by ID.
     *
     * @param warehouseId The warehouse ID
     * @return The warehouse, or null if not found
     */
    public Warehouse getWarehouse(String warehouseId) {
        return warehouses.get(warehouseId);
    }

    /**
     * Gets all warehouses.
     *
     * @return An unmodifiable collection of all warehouses
     */
    public Collection<Warehouse> getAllWarehouses() {
        return Collections.unmodifiableCollection(warehouses.values());
    }

    /**
     * Removes a warehouse from the manager.
     *
     * @param warehouseId The warehouse ID
     * @return true if removed, false if not found
     */
    public boolean removeWarehouse(String warehouseId) {
        return warehouses.remove(warehouseId) != null;
    }

    /**
     * Finds a product across all warehouses.
     *
     * @param productId The product ID
     * @return Map of warehouse IDs to products found
     */
    public Map<String, Product> findProductAcrossWarehouses(String productId) {
        Map<String, Product> results = new HashMap<>();
        for (Map.Entry<String, Warehouse> entry : warehouses.entrySet()) {
            Product product = entry.getValue().getProduct(productId);
            if (product != null) {
                results.put(entry.getKey(), product);
            }
        }
        return results;
    }

    /**
     * Gets total quantity of a product across all warehouses.
     *
     * @param productId The product ID
     * @return The total quantity available
     */
    public int getTotalQuantityAcrossWarehouses(String productId) {
        int total = 0;
        for (Warehouse warehouse : warehouses.values()) {
            Product product = warehouse.getProduct(productId);
            if (product != null) {
                total += product.getQuantity();
            }
        }
        return total;
    }

    /**
     * Gets all products with low stock across all warehouses.
     *
     * @return Map of warehouse IDs to lists of low stock products
     */
    public Map<String, List<Product>> getLowStockAcrossWarehouses() {
        Map<String, List<Product>> results = new HashMap<>();
        for (Map.Entry<String, Warehouse> entry : warehouses.entrySet()) {
            List<Product> lowStock = entry.getValue().getLowStockProducts();
            if (!lowStock.isEmpty()) {
                results.put(entry.getKey(), lowStock);
            }
        }
        return results;
    }

    /**
     * Transfers stock from one warehouse to another.
     *
     * @param productId The product ID
     * @param fromWarehouseId The source warehouse ID
     * @param toWarehouseId The destination warehouse ID
     * @param quantity The quantity to transfer
     * @throws ProductNotFoundException if product not found
     * @throws InsufficientStockException if insufficient stock
     */
    public void transferStock(String productId, String fromWarehouseId,
                            String toWarehouseId, int quantity)
            throws ProductNotFoundException, InsufficientStockException {
        Warehouse fromWarehouse = warehouses.get(fromWarehouseId);
        Warehouse toWarehouse = warehouses.get(toWarehouseId);

        if (fromWarehouse == null) {
            throw new IllegalArgumentException("Source warehouse not found: " + fromWarehouseId);
        }
        if (toWarehouse == null) {
            throw new IllegalArgumentException("Destination warehouse not found: " + toWarehouseId);
        }

        // Fulfill from source (this will check stock availability)
        fromWarehouse.fulfillOrder(productId, quantity);

        // Add to destination
        toWarehouse.receiveShipment(productId, quantity);
    }

    /**
     * Saves all warehouses to files.
     *
     * @return Map of warehouse IDs to file paths
     * @throws IOException if file operations fail
     */
    public Map<String, String> saveAllWarehouses() throws IOException {
        Map<String, String> results = new HashMap<>();
        for (Warehouse warehouse : warehouses.values()) {
            String filepath = InventoryPersistence.saveWarehouse(warehouse);
            results.put(warehouse.getWarehouseId(), filepath);
        }
        return results;
    }

    /**
     * Loads all saved warehouses from files.
     *
     * @return Number of warehouses loaded
     * @throws IOException if file operations fail
     */
    public int loadAllWarehouses() throws IOException {
        List<String> savedWarehouses = InventoryPersistence.listSavedWarehouses();
        int loaded = 0;

        for (String warehouseId : savedWarehouses) {
            try {
                // Try to load with default location
                Warehouse warehouse = InventoryPersistence.loadWarehouse(
                    warehouseId, "Loaded Location");
                addWarehouse(warehouse);
                loaded++;
            } catch (Exception e) {
                System.err.println("Failed to load warehouse: " + warehouseId);
                System.err.println("Error: " + e.getMessage());
            }
        }

        return loaded;
    }

    /**
     * Gets the total number of warehouses.
     *
     * @return The warehouse count
     */
    public int getWarehouseCount() {
        return warehouses.size();
    }

    /**
     * Generates a summary report of all warehouses.
     *
     * @return A formatted summary string
     */
    public String generateSummaryReport() {
        StringBuilder report = new StringBuilder();
        report.append("=" .repeat(70)).append("\n");
        report.append("WAREHOUSE MANAGEMENT SYSTEM REPORT\n");
        report.append("=" .repeat(70)).append("\n");
        report.append("Total Warehouses: ").append(warehouses.size()).append("\n\n");

        for (Warehouse warehouse : warehouses.values()) {
            report.append("Warehouse: ").append(warehouse.getWarehouseId()).append("\n");
            report.append("  Location: ").append(warehouse.getLocation()).append("\n");
            report.append("  Total Products: ").append(warehouse.getProductCount()).append("\n");

            List<Product> lowStock = warehouse.getLowStockProducts();
            report.append("  Low Stock Items: ").append(lowStock.size()).append("\n");

            if (!lowStock.isEmpty()) {
                report.append("  Alert Items:\n");
                for (Product product : lowStock) {
                    report.append(String.format("    - %s: %d units (threshold: %d)\n",
                        product.getName(), product.getQuantity(), product.getReorderThreshold()));
                }
            }
            report.append("\n");
        }

        report.append("=" .repeat(70)).append("\n");
        return report.toString();
    }
}
