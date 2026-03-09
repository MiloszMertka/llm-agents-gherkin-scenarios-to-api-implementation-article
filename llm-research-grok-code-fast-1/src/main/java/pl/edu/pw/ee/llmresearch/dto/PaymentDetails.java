package pl.edu.pw.ee.llmresearch.dto;

public record PaymentDetails(
        String cardNumber,
        String expiryDate,
        String cvv) {
}