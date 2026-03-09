package pl.edu.pw.ee.llmresearch.exception;

public class InvalidPaymentException extends RuntimeException {
    public InvalidPaymentException() {
        super("Invalid payment details provided");
    }
}
