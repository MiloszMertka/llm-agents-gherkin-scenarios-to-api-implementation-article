package pl.edu.pw.ee.llmresearch.domain;

import java.math.BigDecimal;
import java.util.List;

public record Order(
        Long id,
        Customer customer,
        List<OrderItem> items,
        OrderStatus status,
        BigDecimal totalPrice) {
}