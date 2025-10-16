# Warehouse Inventory Tracker System

[![Java](https://img.shields.io/badge/Java-11%2B-blue.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)

A comprehensive, event-based warehouse inventory management system implemented in Java, featuring real-time monitoring, multithreading support, and persistent storage.

![Warehouse System](https://img.shields.io/badge/Design%20Pattern-Observer-orange) ![Thread Safe](https://img.shields.io/badge/Thread-Safe-success)

## Table of Contents
- [Features](#features)
- [Architecture](#architecture)
- [Installation](#installation)
- [Usage Examples](#usage-examples)
- [Running the Demo](#running-the-demonstration)
- [Documentation](#documentation)
- [Contributing](#contributing)
- [License](#license)

## Quick Start

```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/warehouse-inventory-tracker.git
cd warehouse-inventory-tracker

# Compile
javac *.java

# Run
java WarehouseInventorySystem
```

## Features

### Core Features
- **Event-Driven Architecture**: Real-time inventory updates using the Observer design pattern
- **Product Management**: Add, track, and manage products with unique IDs, quantities, and reorder thresholds
- **Inventory Operations**: Receive shipments and fulfill orders with automatic stock updates
- **Automatic Alerts**: Low stock notifications when quantities fall below thresholds
- **Thread-Safe Operations**: Concurrent access support using locks and concurrent collections

### Bonus Features
- **Multithreading**: Handle simultaneous stock updates safely
- **File Persistence**: Save and load inventory state to/from text files
- **Multi-Warehouse Support**: Manage multiple warehouses with stock transfers
- **Comprehensive Error Handling**: Custom exceptions for better error reporting

## Architecture

### Design Patterns
1. **Observer Pattern**: `StockObserver` interface with multiple implementations
2. **Encapsulation**: Private fields with controlled access through methods
3. **Thread-Safety**: Synchronized methods and concurrent collections

### Class Structure

```
├── Product.java                      # Product entity with encapsulation
├── StockObserver.java                # Observer interface
├── ConsoleAlertService.java          # Console-based observer
├── EmailAlertService.java            # Email-based observer (simulated)
├── Warehouse.java                    # Main warehouse management class
├── InventoryPersistence.java         # File I/O operations
├── WarehouseManager.java             # Multi-warehouse coordinator
├── ProductNotFoundException.java     # Custom exception
├── InsufficientStockException.java   # Custom exception
└── WarehouseInventorySystem.java     # Main demonstration class
```

## Class Details

### 1. Product
- Encapsulated product information (ID, name, quantity, threshold)
- Thread-safe quantity operations
- CSV serialization support for persistence
- Input validation in constructor

### 2. StockObserver (Interface)
- `onLowStock()`: Triggered when stock falls below threshold
- `onShipmentReceived()`: Triggered when shipment arrives
- `onOrderFulfilled()`: Triggered when order is fulfilled
- `onProductAdded()`: Triggered when new product is added

### 3. Warehouse
- **Thread-safe** using `ReentrantReadWriteLock` and `ConcurrentHashMap`
- Observer registration and notification
- Operations:
  - `addProduct()`: Add new products
  - `receiveShipment()`: Increase stock
  - `fulfillOrder()`: Decrease stock with validation
  - `getLowStockProducts()`: Query products below threshold

### 4. InventoryPersistence
- Save warehouse inventory to CSV files
- Load warehouse from saved files
- Export detailed inventory reports
- List all saved warehouses

### 5. WarehouseManager
- Manage multiple warehouses
- Global observer registration
- Cross-warehouse operations:
  - Find products across warehouses
  - Calculate total quantities
  - Transfer stock between warehouses
- Bulk save/load operations

## Usage Examples

### Basic Usage

```java
// Create warehouse
Warehouse warehouse = new Warehouse("WH001", "Mumbai");

// Register observers
warehouse.registerObserver(new ConsoleAlertService());
warehouse.registerObserver(new EmailAlertService("manager@company.com"));

// Add product
Product laptop = new Product("LAPTOP-001", "Laptop", 0, 5);
warehouse.addProduct(laptop);

// Receive shipment
warehouse.receiveShipment("LAPTOP-001", 10);

// Fulfill order
warehouse.fulfillOrder("LAPTOP-001", 6);  // Triggers low stock alert!
```

### Multithreading

```java
ExecutorService executor = Executors.newFixedThreadPool(10);

for (int i = 0; i < 100; i++) {
    executor.submit(() -> {
        try {
            warehouse.receiveShipment("PROD-001", 5);
        } catch (Exception e) {
            e.printStackTrace();
        }
    });
}

executor.shutdown();
```

### File Persistence

```java
// Save warehouse
String filepath = InventoryPersistence.saveWarehouse(warehouse);

// Load warehouse
Warehouse loaded = InventoryPersistence.loadWarehouse("WH001", "Mumbai");

// Export report
InventoryPersistence.exportInventoryReport(warehouse, "report.txt");
```

### Multi-Warehouse

```java
WarehouseManager manager = new WarehouseManager();

Warehouse wh1 = manager.createWarehouse("WH-NORTH", "Delhi");
Warehouse wh2 = manager.createWarehouse("WH-SOUTH", "Bangalore");

// Transfer stock
manager.transferStock("PROD-001", "WH-NORTH", "WH-SOUTH", 50);

// Get total quantity across all warehouses
int total = manager.getTotalQuantityAcrossWarehouses("PROD-001");
```

## Error Handling

The system provides comprehensive error handling:

1. **ProductNotFoundException**: When product ID is not found
2. **InsufficientStockException**: When trying to fulfill more than available
3. **IllegalArgumentException**: For invalid inputs (negative quantities, null values, etc.)

```java
try {
    warehouse.fulfillOrder("PROD-001", 100);
} catch (ProductNotFoundException e) {
    System.out.println("Product: " + e.getProductId() + " not found");
} catch (InsufficientStockException e) {
    System.out.println("Requested: " + e.getRequested());
    System.out.println("Available: " + e.getAvailable());
}
```

## Installation

### Prerequisites
- Java Development Kit (JDK) 11 or higher
- Git (for cloning)

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/warehouse-inventory-tracker.git
   cd warehouse-inventory-tracker
   ```

2. **Compile all Java files**
   ```bash
   javac *.java
   ```

3. **Run the demonstration**
   ```bash
   java WarehouseInventorySystem
   ```

## Running the Demonstration

The demonstration includes:
1. ✅ Basic workflow (as per requirements)
2. ✅ Multiple observers
3. ✅ Multithreading stress test
4. ✅ File persistence
5. ✅ Multi-warehouse operations
6. ✅ Error handling scenarios

### Expected Output
The system will demonstrate all features with timestamped console logs and email alerts.

## Thread Safety

The system uses multiple strategies for thread safety:

1. **ReentrantReadWriteLock**: In Warehouse class for read/write operations
2. **ConcurrentHashMap**: For storing inventory
3. **CopyOnWriteArrayList**: For observer list
4. **Synchronized methods**: In Product class for quantity updates

This ensures that:
- Multiple threads can read simultaneously
- Write operations are exclusive
- No race conditions occur
- Data consistency is maintained

## File Storage

Inventory is saved in CSV format:
```
# Warehouse: WH001
# Location: Mumbai
# ProductID,Name,Quantity,ReorderThreshold
LAPTOP-001,Laptop,10,5
PHONE-001,Smartphone,20,10
```

Files are stored in the `warehouse_data/` directory.

## Requirements Met

-  Product class with proper encapsulation
-  Warehouse class with inventory operations
-  StockObserver interface for alerts
-  Observer pattern implementation
-  Event-driven updates
-  HashMap for storage
-  Method-based operations (no direct field access)
-  Error handling with custom exceptions
-  Multithreading support
-  File persistence
-  Multi-warehouse system

## OOP Principles

1. **Encapsulation**: All fields are private with controlled access
2. **Abstraction**: StockObserver interface abstracts notification mechanism
3. **Loose Coupling**: Observers are decoupled from warehouse implementation
4. **Single Responsibility**: Each class has a clear, focused purpose
5. **Open/Closed**: Easy to add new observer types without modifying existing code

## Performance Considerations

- Concurrent collections minimize lock contention
- Read-write locks allow multiple concurrent reads
- Fair locking prevents thread starvation
- Efficient HashMap lookups (O(1) average case)

## Future Enhancements

- Database integration (replace in-memory storage)
- REST API for remote access
- Web dashboard for visualization
- Barcode/QR code scanning
- Supplier integration
- Predictive analytics for reordering
- Mobile app notifications

## Documentation

- [Problem Statement](PROBLEM_STATEMENT.md) - Original requirements
- [Contributing Guidelines](CONTRIBUTING.md) - How to contribute
- [License](LICENSE) - MIT License

## Project Structure

```
warehouse-inventory-tracker/
│
├── Product.java                       # Core product entity
├── StockObserver.java                 # Observer pattern interface
├── ConsoleAlertService.java           # Console notifications
├── EmailAlertService.java             # Email notifications (simulated)
├── Warehouse.java                     # Main warehouse logic
├── InventoryPersistence.java          # File I/O operations
├── WarehouseManager.java              # Multi-warehouse coordinator
├── ProductNotFoundException.java      # Custom exception
├── InsufficientStockException.java    # Custom exception
├── WarehouseInventorySystem.java      # Demo application
│
├── README.md                          # This file
├── LICENSE                            # MIT License
├── CONTRIBUTING.md                    # Contribution guidelines
├── PROBLEM_STATEMENT.md               # Original requirements
└── .gitignore                         # Git ignore rules
```

## Screenshots

### Console Output Example
```
[2025-10-16 13:42:03] ALERT: Low stock for 'Laptop' (ID: LAPTOP-001) - Only 4 units left!
[2025-10-16 13:42:03] INFO: Shipment received for 'Laptop' (ID: LAPTOP-001) - Added 10 units.
```

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) for details on our code of conduct and the process for submitting pull requests.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Author

**Nilesh Namdev**

## Acknowledgments

- Design pattern inspiration from Gang of Four
- Thread-safety principles from Java Concurrency in Practice
- Built as a demonstration of production-quality Java code

## Support

If you find this project helpful, please ⭐ star the repository!

For issues or questions, please [open an issue](https://github.com/YOUR_USERNAME/warehouse-inventory-tracker/issues).
