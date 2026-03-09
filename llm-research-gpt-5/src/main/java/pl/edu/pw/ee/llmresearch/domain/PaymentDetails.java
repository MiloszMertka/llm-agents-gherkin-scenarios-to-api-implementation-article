package pl.edu.pw.ee.llmresearch.domain;

public record PaymentDetails(
        String cardNumber,
        String expiryDate,
        String cvv) {
}
