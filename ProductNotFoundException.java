/**
 * Exception thrown when a product with the specified ID is not found in the warehouse.
 */
public class ProductNotFoundException extends Exception {
    private final String productId;

    public ProductNotFoundException(String productId) {
        super("Product with ID '" + productId + "' not found in the warehouse.");
        this.productId = productId;
    }

    public String getProductId() {
        return productId;
    }
}
