package pl.edu.pw.ee.llmresearch.model;

import java.math.BigDecimal;

public record OrderItem(
        Product product,
        int quantity,
        BigDecimal price) {
}