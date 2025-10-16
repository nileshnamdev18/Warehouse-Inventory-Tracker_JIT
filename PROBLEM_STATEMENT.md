- Problem Statement: Warehouse Inventory Tracker (Event-based)
Background:
A warehouse manages different types of items and requires a system to monitor inventory in real-time. When shipments arrive or customer orders are fulfilled, the system should automatically update stock levels and trigger alerts when quantities drop below a predefined threshold.
Problem Description:
Design and implement a Java application to simulate an event-based warehouse inventory tracker. The system should:
Maintain a list of products, each with a unique ID, name, quantity, and reorder threshold.
Allow updating stock when shipments arrive (increase quantity).
Allow reducing stock when customer orders are fulfilled (decrease quantity).
Automatically trigger a “Restock Alert” when the quantity falls below the threshold.
Support adding new products dynamically.
Functional Requirements:
Create a Product class.
Create a Warehouse class to manage inventory operations such as addProduct, receiveShipment, and fulfillOrder.
Create a StockObserver or AlertService interface to trigger alerts when stock levels drop below the threshold.
Implement event-driven updates using the Observer pattern or similar callback mechanism.
Example Workflow:
Add a new product “Laptop” with a reorder threshold of 5.
Receive a shipment of 10 units (total = 10).
Fulfill 6 orders (remaining = 4).
System triggers alert: “Low stock for Laptop – only 4 left!”
Constraints:
No database usage — use in-memory collections only (HashMap or List).
All operations must be performed through methods, not direct field access.
Proper handling of invalid product IDs and insufficient stock scenarios.
Bonus Challenges:
Implement multithreading to handle simultaneous stock updates.
Persist inventory state to a simple text file between runs.
Provide an option to simulate multiple warehouses.
Evaluation Criteria:
OOP Principles: Encapsulation, abstraction, and loose coupling.
Collections Usage: Efficient data storage and retrieval.
Design Pattern: Correct implementation of the Observer pattern or event mechanism.
Error Handling: Graceful error reporting.
Code Clarity and Modularity.