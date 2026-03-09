package pl.edu.pw.ee.llmresearch.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(final Long id) {
        super("Order with id " + id + " not found");
    }
}
