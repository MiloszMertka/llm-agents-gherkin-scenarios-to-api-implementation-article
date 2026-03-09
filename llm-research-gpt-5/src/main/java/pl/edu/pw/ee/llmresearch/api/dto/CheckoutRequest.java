package pl.edu.pw.ee.llmresearch.api.dto;

import pl.edu.pw.ee.llmresearch.domain.PaymentDetails;
import pl.edu.pw.ee.llmresearch.domain.ShippingDetails;

public record CheckoutRequest(ShippingDetails shipping, PaymentDetails payment) {
}
