package pl.edu.pw.ee.llmresearch.dto;

import pl.edu.pw.ee.llmresearch.model.OrderStatus;

public record OrderResponse(Long orderId, OrderStatus status, String message) {
}
