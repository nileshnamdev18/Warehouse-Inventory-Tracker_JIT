import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Concrete implementation of StockObserver that logs alerts to the console.
 */
public class ConsoleAlertService implements StockObserver {
    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void onLowStock(Product product) {
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        System.out.println(String.format(
            "[%s] ALERT: Low stock for '%s' (ID: %s) - Only %d units left! Reorder threshold: %d",
            timestamp, product.getName(), product.getProductId(),
            product.getQuantity(), product.getReorderThreshold()
        ));
    }

    @Override
    public void onShipmentReceived(Product product, int quantityAdded) {
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        System.out.println(String.format(
            "[%s] INFO: Shipment received for '%s' (ID: %s) - Added %d units. New total: %d",
            timestamp, product.getName(), product.getProductId(),
            quantityAdded, product.getQuantity()
        ));
    }

    @Override
    public void onOrderFulfilled(Product product, int quantityFulfilled) {
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        System.out.println(String.format(
            "[%s] INFO: Order fulfilled for '%s' (ID: %s) - Removed %d units. Remaining: %d",
            timestamp, product.getName(), product.getProductId(),
            quantityFulfilled, product.getQuantity()
        ));
    }

    @Override
    public void onProductAdded(Product product) {
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        System.out.println(String.format(
            "[%s] INFO: New product added - '%s' (ID: %s) with %d units",
            timestamp, product.getName(), product.getProductId(),
            product.getQuantity()
        ));
    }
}
