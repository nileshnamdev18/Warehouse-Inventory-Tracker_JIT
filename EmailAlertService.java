import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Concrete implementation of StockObserver that simulates sending email alerts.
 * In a real system, this would integrate with an email service provider.
 */
public class EmailAlertService implements StockObserver {
    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final String recipientEmail;

    public EmailAlertService(String recipientEmail) {
        if (recipientEmail == null || recipientEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Recipient email cannot be null or empty");
        }
        this.recipientEmail = recipientEmail;
    }

    @Override
    public void onLowStock(Product product) {
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        String subject = "URGENT: Low Stock Alert - " + product.getName();
        String body = String.format(
            "Product: %s (ID: %s)\n" +
            "Current Stock: %d units\n" +
            "Reorder Threshold: %d units\n" +
            "Action Required: Please reorder immediately!",
            product.getName(), product.getProductId(),
            product.getQuantity(), product.getReorderThreshold()
        );
        sendEmail(subject, body, timestamp);
    }

    @Override
    public void onShipmentReceived(Product product, int quantityAdded) {
        // Only send email for significant shipments (optional)
        if (quantityAdded >= 50) {
            String timestamp = LocalDateTime.now().format(TIME_FORMAT);
            String subject = "Shipment Received - " + product.getName();
            String body = String.format(
                "Product: %s (ID: %s)\n" +
                "Quantity Added: %d units\n" +
                "New Total: %d units",
                product.getName(), product.getProductId(),
                quantityAdded, product.getQuantity()
            );
            sendEmail(subject, body, timestamp);
        }
    }

    @Override
    public void onOrderFulfilled(Product product, int quantityFulfilled) {
        // Optional: Could send emails for large orders
    }

    @Override
    public void onProductAdded(Product product) {
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        String subject = "New Product Added - " + product.getName();
        String body = String.format(
            "Product: %s (ID: %s)\n" +
            "Initial Stock: %d units\n" +
            "Reorder Threshold: %d units",
            product.getName(), product.getProductId(),
            product.getQuantity(), product.getReorderThreshold()
        );
        sendEmail(subject, body, timestamp);
    }

    /**
     * Simulates sending an email. In production, this would use a real email service.
     *
     * @param subject The email subject
     * @param body The email body
     * @param timestamp The timestamp of the event
     */
    private void sendEmail(String subject, String body, String timestamp) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("EMAIL SENT TO: " + recipientEmail);
        System.out.println("TIMESTAMP: " + timestamp);
        System.out.println("SUBJECT: " + subject);
        System.out.println("-".repeat(60));
        System.out.println(body);
        System.out.println("=".repeat(60) + "\n");
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }
}
