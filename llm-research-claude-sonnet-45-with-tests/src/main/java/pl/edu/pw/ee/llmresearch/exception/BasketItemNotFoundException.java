package pl.edu.pw.ee.llmresearch.exception;

public class BasketItemNotFoundException extends RuntimeException {
    public BasketItemNotFoundException(Long id) {
        super("Basket item with id " + id + " not found");
    }
}
