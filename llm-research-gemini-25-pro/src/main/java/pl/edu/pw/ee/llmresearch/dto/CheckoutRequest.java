package pl.edu.pw.ee.llmresearch.dto;

import pl.edu.pw.ee.llmresearch.model.Customer;
import pl.edu.pw.ee.llmresearch.model.PaymentDetails;

public record CheckoutRequest(Customer customer, PaymentDetails paymentDetails) {
}
