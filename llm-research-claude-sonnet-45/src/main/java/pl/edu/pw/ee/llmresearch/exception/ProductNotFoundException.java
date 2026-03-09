package pl.edu.pw.ee.llmresearch.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(final Long id) {
        super("Product with id " + id + " not found");
    }
}
