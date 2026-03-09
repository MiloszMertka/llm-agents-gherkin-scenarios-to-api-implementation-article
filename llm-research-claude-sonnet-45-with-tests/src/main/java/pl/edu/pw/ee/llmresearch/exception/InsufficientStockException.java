package pl.edu.pw.ee.llmresearch.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long productId) {
        super("Insufficient stock for product with id " + productId);
    }

    public InsufficientStockException(String message) {
        super(message);
    }
}
