package pl.edu.pw.ee.llmresearch.dto;

import pl.edu.pw.ee.llmresearch.model.Customer;

public record CheckoutRequest(
        Customer shippingDetails,
        PaymentDetails paymentDetails) {
}