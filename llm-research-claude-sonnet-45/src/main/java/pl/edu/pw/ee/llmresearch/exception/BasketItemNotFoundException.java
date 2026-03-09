package pl.edu.pw.ee.llmresearch.exception;

public class BasketItemNotFoundException extends RuntimeException {
    public BasketItemNotFoundException(final Long productId) {
        super("Product with id " + productId + " not found in basket");
    }
}
