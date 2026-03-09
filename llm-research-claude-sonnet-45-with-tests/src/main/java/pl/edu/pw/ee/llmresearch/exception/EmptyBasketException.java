package pl.edu.pw.ee.llmresearch.exception;

public class EmptyBasketException extends RuntimeException {
    public EmptyBasketException() {
        super("Basket is empty");
    }
}
