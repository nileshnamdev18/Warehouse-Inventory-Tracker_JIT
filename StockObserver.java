/**
 * Observer interface for the Observer design pattern.
 * Observers are notified when significant stock events occur in the warehouse.
 */
public interface StockObserver {

    /**
     * Called when a product's stock falls below the reorder threshold.
     *
     * @param product The product with low stock
     */
    void onLowStock(Product product);

    /**
     * Called when a shipment is received.
     *
     * @param product The product that received shipment
     * @param quantityAdded The amount added to stock
     */
    void onShipmentReceived(Product product, int quantityAdded);

    /**
     * Called when an order is fulfilled.
     *
     * @param product The product from which stock was reduced
     * @param quantityFulfilled The amount fulfilled
     */
    void onOrderFulfilled(Product product, int quantityFulfilled);

    /**
     * Called when a new product is added to the warehouse.
     *
     * @param product The newly added product
     */
    void onProductAdded(Product product);
}
