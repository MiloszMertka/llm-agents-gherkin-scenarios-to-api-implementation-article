package pl.edu.pw.ee.llmresearch.domain;

import java.math.BigDecimal;

public record OrderItem(
        Long id,
        String name,
        Integer quantity,
        BigDecimal price) {
}
