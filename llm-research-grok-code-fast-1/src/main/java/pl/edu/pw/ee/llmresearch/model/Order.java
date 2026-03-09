package pl.edu.pw.ee.llmresearch.model;

import java.time.LocalDateTime;
import java.util.List;

public record Order(
        Long id,
        Customer customer,
        List<OrderItem> items,
        OrderStatus status,
        LocalDateTime createdAt) {
}