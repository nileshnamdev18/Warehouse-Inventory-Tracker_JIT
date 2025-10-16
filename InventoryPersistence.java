import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Handles persistence of warehouse inventory to and from text files.
 * Implements the bonus feature of saving/loading inventory state.
 */
public class InventoryPersistence {
    private static final String DEFAULT_DIRECTORY = "warehouse_data";
    private static final String FILE_EXTENSION = ".csv";

    /**
     * Saves a warehouse's inventory to a file.
     *
     * @param warehouse The warehouse to save
     * @return The file path where data was saved
     * @throws IOException if file operations fail
     */
    public static String saveWarehouse(Warehouse warehouse) throws IOException {
        if (warehouse == null) {
            throw new IllegalArgumentException("Warehouse cannot be null");
        }

        // Create directory if it doesn't exist
        Path directory = Paths.get(DEFAULT_DIRECTORY);
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
        }

        // Create filename based on warehouse ID
        String filename = warehouse.getWarehouseId() + FILE_EXTENSION;
        Path filepath = directory.resolve(filename);

        try (BufferedWriter writer = Files.newBufferedWriter(filepath)) {
            // Write header: warehouse info
            writer.write("# Warehouse: " + warehouse.getWarehouseId());
            writer.newLine();
            writer.write("# Location: " + warehouse.getLocation());
            writer.newLine();
            writer.write("# ProductID,Name,Quantity,ReorderThreshold");
            writer.newLine();

            // Write each product
            Collection<Product> products = warehouse.getAllProducts();
            for (Product product : products) {
                writer.write(product.toCSV());
                writer.newLine();
            }
        }

        return filepath.toString();
    }

    /**
     * Loads a warehouse's inventory from a file.
     *
     * @param warehouseId The warehouse ID
     * @param location The warehouse location
     * @return A warehouse loaded with saved inventory
     * @throws IOException if file operations fail
     * @throws FileNotFoundException if warehouse file doesn't exist
     */
    public static Warehouse loadWarehouse(String warehouseId, String location)
            throws IOException {
        if (warehouseId == null || warehouseId.trim().isEmpty()) {
            throw new IllegalArgumentException("Warehouse ID cannot be null or empty");
        }

        String filename = warehouseId + FILE_EXTENSION;
        Path filepath = Paths.get(DEFAULT_DIRECTORY, filename);

        if (!Files.exists(filepath)) {
            throw new FileNotFoundException(
                "No saved data found for warehouse: " + warehouseId);
        }

        Warehouse warehouse = new Warehouse(warehouseId, location);

        try (BufferedReader reader = Files.newBufferedReader(filepath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Skip comments and empty lines
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }

                try {
                    Product product = Product.fromCSV(line);
                    warehouse.addProduct(product);
                } catch (Exception e) {
                    System.err.println("Warning: Failed to parse line: " + line);
                    System.err.println("Error: " + e.getMessage());
                }
            }
        }

        return warehouse;
    }

    /**
     * Checks if a saved warehouse file exists.
     *
     * @param warehouseId The warehouse ID
     * @return true if saved file exists, false otherwise
     */
    public static boolean warehouseFileExists(String warehouseId) {
        String filename = warehouseId + FILE_EXTENSION;
        Path filepath = Paths.get(DEFAULT_DIRECTORY, filename);
        return Files.exists(filepath);
    }

    /**
     * Deletes a warehouse's saved data file.
     *
     * @param warehouseId The warehouse ID
     * @return true if file was deleted, false if it didn't exist
     * @throws IOException if deletion fails
     */
    public static boolean deleteWarehouseFile(String warehouseId) throws IOException {
        String filename = warehouseId + FILE_EXTENSION;
        Path filepath = Paths.get(DEFAULT_DIRECTORY, filename);
        return Files.deleteIfExists(filepath);
    }

    /**
     * Lists all saved warehouse files.
     *
     * @return List of warehouse IDs that have saved data
     * @throws IOException if directory operations fail
     */
    public static List<String> listSavedWarehouses() throws IOException {
        Path directory = Paths.get(DEFAULT_DIRECTORY);
        if (!Files.exists(directory)) {
            return Collections.emptyList();
        }

        List<String> warehouseIds = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, "*" + FILE_EXTENSION)) {
            for (Path entry : stream) {
                String filename = entry.getFileName().toString();
                String warehouseId = filename.substring(0, filename.length() - FILE_EXTENSION.length());
                warehouseIds.add(warehouseId);
            }
        }
        return warehouseIds;
    }

    /**
     * Exports inventory report to a formatted text file.
     *
     * @param warehouse The warehouse to export
     * @param reportPath The path for the report file
     * @throws IOException if file operations fail
     */
    public static void exportInventoryReport(Warehouse warehouse, String reportPath)
            throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(reportPath))) {
            writer.write("=" .repeat(70));
            writer.newLine();
            writer.write("WAREHOUSE INVENTORY REPORT");
            writer.newLine();
            writer.write("=" .repeat(70));
            writer.newLine();
            writer.write("Warehouse ID: " + warehouse.getWarehouseId());
            writer.newLine();
            writer.write("Location: " + warehouse.getLocation());
            writer.newLine();
            writer.write("Total Products: " + warehouse.getProductCount());
            writer.newLine();
            writer.write("=" .repeat(70));
            writer.newLine();
            writer.newLine();

            // Product details
            writer.write(String.format("%-15s %-25s %10s %10s %8s",
                "Product ID", "Name", "Quantity", "Threshold", "Status"));
            writer.newLine();
            writer.write("-".repeat(70));
            writer.newLine();

            Collection<Product> products = warehouse.getAllProducts();
            for (Product product : products) {
                String status = product.isBelowThreshold() ? "LOW" : "OK";
                writer.write(String.format("%-15s %-25s %10d %10d %8s",
                    product.getProductId(),
                    product.getName(),
                    product.getQuantity(),
                    product.getReorderThreshold(),
                    status));
                writer.newLine();
            }

            // Low stock section
            List<Product> lowStock = warehouse.getLowStockProducts();
            if (!lowStock.isEmpty()) {
                writer.newLine();
                writer.write("=" .repeat(70));
                writer.newLine();
                writer.write("LOW STOCK ALERT (" + lowStock.size() + " products)");
                writer.newLine();
                writer.write("=" .repeat(70));
                writer.newLine();
                for (Product product : lowStock) {
                    writer.write(String.format("- %s: %d units (threshold: %d)",
                        product.getName(), product.getQuantity(), product.getReorderThreshold()));
                    writer.newLine();
                }
            }
        }
    }
}
