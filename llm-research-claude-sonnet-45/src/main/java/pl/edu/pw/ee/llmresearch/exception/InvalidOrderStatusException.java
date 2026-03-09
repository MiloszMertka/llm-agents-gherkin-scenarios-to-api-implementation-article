package pl.edu.pw.ee.llmresearch.exception;

public class InvalidOrderStatusException extends RuntimeException {
    public InvalidOrderStatusException(final String message) {
        super(message);
    }
}
