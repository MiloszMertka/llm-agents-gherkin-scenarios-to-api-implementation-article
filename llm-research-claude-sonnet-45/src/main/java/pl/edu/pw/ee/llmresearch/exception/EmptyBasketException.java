package pl.edu.pw.ee.llmresearch.exception;

public class EmptyBasketException extends RuntimeException {
    public EmptyBasketException() {
        super("Cannot proceed to checkout with an empty basket");
    }
}
