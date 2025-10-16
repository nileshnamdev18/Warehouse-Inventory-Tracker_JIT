import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

/**
 * Main demonstration class for the Warehouse Inventory Tracker System.
 * Demonstrates all features including:
 * - Observer pattern for event notifications
 * - Multithreading for concurrent operations
 * - File persistence for saving/loading state
 * - Multi-warehouse management
 */
public class WarehouseInventorySystem {

    public static void main(String[] args) {
        System.out.println("=" .repeat(80));
        System.out.println("WAREHOUSE INVENTORY TRACKER SYSTEM");
        System.out.println("Event-Based Real-Time Monitoring");
        System.out.println("=" .repeat(80));
        System.out.println();

        try {
            // Demo 1: Basic workflow as per requirements
            demonstrateBasicWorkflow();

            // Demo 2: Multiple observers
            demonstrateMultipleObservers();

            // Demo 3: Multithreading
            demonstrateMultithreading();

            // Demo 4: File persistence
            demonstrateFilePersistence();

            // Demo 5: Multi-warehouse system
            demonstrateMultiWarehouse();

            // Demo 6: Error handling
            demonstrateErrorHandling();

            System.out.println("\n" + "=" .repeat(80));
            System.out.println("ALL DEMONSTRATIONS COMPLETED SUCCESSFULLY!");
            System.out.println("=" .repeat(80));

        } catch (Exception e) {
            System.err.println("Error during demonstration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Demo 1: Demonstrates the basic workflow from the requirements.
     */
    private static void demonstrateBasicWorkflow() {
        System.out.println("\n" + "=" .repeat(80));
        System.out.println("DEMO 1: BASIC WORKFLOW");
        System.out.println("=" .repeat(80));

        // Create warehouse
        Warehouse warehouse = new Warehouse("WH001", "Mumbai Central");

        // Register observer
        ConsoleAlertService alertService = new ConsoleAlertService();
        warehouse.registerObserver(alertService);

        // Add product "Laptop" with reorder threshold of 5
        Product laptop = new Product("LAPTOP-001", "Laptop", 0, 5);
        warehouse.addProduct(laptop);

        try {
            // Receive shipment of 10 units (total = 10)
            System.out.println("\n--- Receiving shipment of 10 units ---");
            warehouse.receiveShipment("LAPTOP-001", 10);

            // Fulfill 6 orders (remaining = 4)
            System.out.println("\n--- Fulfilling order of 6 units ---");
            warehouse.fulfillOrder("LAPTOP-001", 6);
            // System should trigger alert: "Low stock for Laptop - only 4 left!"

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }

        System.out.println("\n--- Final State ---");
        System.out.println(laptop);
    }

    /**
     * Demo 2: Demonstrates multiple observers working simultaneously.
     */
    private static void demonstrateMultipleObservers() {
        System.out.println("\n" + "=" .repeat(80));
        System.out.println("DEMO 2: MULTIPLE OBSERVERS");
        System.out.println("=" .repeat(80));

        Warehouse warehouse = new Warehouse("WH002", "Delhi Distribution Center");

        // Register multiple observers
        ConsoleAlertService consoleAlert = new ConsoleAlertService();
        EmailAlertService emailAlert = new EmailAlertService("manager@warehouse.com");

        warehouse.registerObserver(consoleAlert);
        warehouse.registerObserver(emailAlert);

        // Add products
        Product phone = new Product("PHONE-001", "Smartphone", 20, 10);
        Product tablet = new Product("TABLET-001", "Tablet", 8, 15);

        warehouse.addProduct(phone);
        warehouse.addProduct(tablet);

        try {
            // Trigger low stock for tablet
            System.out.println("\n--- Fulfilling large order for Tablet ---");
            warehouse.fulfillOrder("TABLET-001", 5);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    /**
     * Demo 3: Demonstrates thread-safe concurrent operations.
     */
    private static void demonstrateMultithreading() throws InterruptedException {
        System.out.println("\n" + "=" .repeat(80));
        System.out.println("DEMO 3: MULTITHREADING - CONCURRENT OPERATIONS");
        System.out.println("=" .repeat(80));

        Warehouse warehouse = new Warehouse("WH003", "Bangalore Tech Hub");
        warehouse.registerObserver(new ConsoleAlertService());

        // Add products
        Product product1 = new Product("PROD-001", "Product A", 100, 20);
        Product product2 = new Product("PROD-002", "Product B", 100, 20);
        warehouse.addProduct(product1);
        warehouse.addProduct(product2);

        System.out.println("\n--- Simulating concurrent shipments and orders ---");
        System.out.println("Running 10 concurrent operations on each product...\n");

        // Create thread pool
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(20);

        // Simulate concurrent operations
        for (int i = 0; i < 10; i++) {
            // Concurrent shipments for Product A
            executor.submit(() -> {
                try {
                    warehouse.receiveShipment("PROD-001", 5);
                } catch (Exception e) {
                    System.err.println("Error in shipment: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });

            // Concurrent orders for Product B
            executor.submit(() -> {
                try {
                    warehouse.fulfillOrder("PROD-002", 10);
                } catch (Exception e) {
                    System.err.println("Error in order: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        // Wait for all operations to complete
        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\n--- Final inventory after concurrent operations ---");
        System.out.println(warehouse.getProduct("PROD-001"));
        System.out.println(warehouse.getProduct("PROD-002"));
    }

    /**
     * Demo 4: Demonstrates file persistence.
     */
    private static void demonstrateFilePersistence() {
        System.out.println("\n" + "=" .repeat(80));
        System.out.println("DEMO 4: FILE PERSISTENCE");
        System.out.println("=" .repeat(80));

        Warehouse warehouse = new Warehouse("WH004", "Chennai Port");
        warehouse.registerObserver(new ConsoleAlertService());

        // Add multiple products
        warehouse.addProduct(new Product("ITEM-001", "Keyboards", 50, 10));
        warehouse.addProduct(new Product("ITEM-002", "Mice", 75, 15));
        warehouse.addProduct(new Product("ITEM-003", "Monitors", 30, 5));

        try {
            // Save warehouse to file
            System.out.println("\n--- Saving warehouse to file ---");
            String filepath = InventoryPersistence.saveWarehouse(warehouse);
            System.out.println("Saved to: " + filepath);

            // Export detailed report
            String reportPath = "warehouse_report.txt";
            InventoryPersistence.exportInventoryReport(warehouse, reportPath);
            System.out.println("Report exported to: " + reportPath);

            // Load warehouse from file
            System.out.println("\n--- Loading warehouse from file ---");
            Warehouse loadedWarehouse = InventoryPersistence.loadWarehouse("WH004", "Chennai Port");
            System.out.println("Loaded warehouse: " + loadedWarehouse);
            System.out.println("Products loaded: " + loadedWarehouse.getProductCount());

            for (Product product : loadedWarehouse.getAllProducts()) {
                System.out.println("  - " + product);
            }

        } catch (IOException e) {
            System.err.println("File operation error: " + e.getMessage());
        }
    }

    /**
     * Demo 5: Demonstrates multi-warehouse management.
     */
    private static void demonstrateMultiWarehouse() {
        System.out.println("\n" + "=" .repeat(80));
        System.out.println("DEMO 5: MULTI-WAREHOUSE SYSTEM");
        System.out.println("=" .repeat(80));

        WarehouseManager manager = new WarehouseManager();

        // Register global observer
        ConsoleAlertService globalAlert = new ConsoleAlertService();
        manager.registerGlobalObserver(globalAlert);

        // Create multiple warehouses
        Warehouse wh1 = manager.createWarehouse("WH-NORTH", "New Delhi");
        Warehouse wh2 = manager.createWarehouse("WH-SOUTH", "Bangalore");
        Warehouse wh3 = manager.createWarehouse("WH-WEST", "Mumbai");

        // Add same product to multiple warehouses
        wh1.addProduct(new Product("WIDGET-001", "Universal Widget", 50, 20));
        wh2.addProduct(new Product("WIDGET-001", "Universal Widget", 30, 20));
        wh3.addProduct(new Product("WIDGET-001", "Universal Widget", 40, 20));

        // Check total quantity across warehouses
        System.out.println("\n--- Product availability across warehouses ---");
        int totalQty = manager.getTotalQuantityAcrossWarehouses("WIDGET-001");
        System.out.println("Total quantity of 'Universal Widget' across all warehouses: " + totalQty);

        Map<String, Product> locations = manager.findProductAcrossWarehouses("WIDGET-001");
        for (Map.Entry<String, Product> entry : locations.entrySet()) {
            System.out.println(String.format("  %s: %d units",
                entry.getKey(), entry.getValue().getQuantity()));
        }

        try {
            // Transfer stock between warehouses
            System.out.println("\n--- Transferring 15 units from WH-NORTH to WH-SOUTH ---");
            manager.transferStock("WIDGET-001", "WH-NORTH", "WH-SOUTH", 15);

            System.out.println("\n--- After transfer ---");
            System.out.println("WH-NORTH: " + wh1.getProduct("WIDGET-001").getQuantity() + " units");
            System.out.println("WH-SOUTH: " + wh2.getProduct("WIDGET-001").getQuantity() + " units");

            // Generate summary report
            System.out.println("\n" + manager.generateSummaryReport());

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    /**
     * Demo 6: Demonstrates error handling.
     */
    private static void demonstrateErrorHandling() {
        System.out.println("\n" + "=" .repeat(80));
        System.out.println("DEMO 6: ERROR HANDLING");
        System.out.println("=" .repeat(80));

        Warehouse warehouse = new Warehouse("WH005", "Test Warehouse");
        warehouse.addProduct(new Product("TEST-001", "Test Product", 10, 5));

        // Test 1: Invalid product ID
        System.out.println("\n--- Test 1: Accessing non-existent product ---");
        try {
            warehouse.receiveShipment("INVALID-ID", 10);
        } catch (ProductNotFoundException e) {
            System.out.println("Caught exception: " + e.getMessage());
        }

        // Test 2: Insufficient stock
        System.out.println("\n--- Test 2: Insufficient stock ---");
        try {
            warehouse.fulfillOrder("TEST-001", 15);
        } catch (InsufficientStockException e) {
            System.out.println("Caught exception: " + e.getMessage());
            System.out.println("  Requested: " + e.getRequested());
            System.out.println("  Available: " + e.getAvailable());
        } catch (ProductNotFoundException e) {
            System.out.println("Caught exception: " + e.getMessage());
        }

        // Test 3: Invalid input validation
        System.out.println("\n--- Test 3: Invalid input validation ---");
        try {
            warehouse.receiveShipment("TEST-001", -5);
        } catch (Exception e) {
            System.out.println("Caught exception: " + e.getMessage());
        }

        // Test 4: Duplicate product
        System.out.println("\n--- Test 4: Duplicate product ---");
        try {
            warehouse.addProduct(new Product("TEST-001", "Duplicate", 5, 2));
        } catch (IllegalArgumentException e) {
            System.out.println("Caught exception: " + e.getMessage());
        }

        System.out.println("\n--- All error cases handled gracefully! ---");
    }
}
