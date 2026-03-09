package pl.edu.pw.ee.llmresearch.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(final Long productId) {
        super("Insufficient stock for product with id " + productId);
    }

    public InsufficientStockException(final String message) {
        super(message);
    }
}
