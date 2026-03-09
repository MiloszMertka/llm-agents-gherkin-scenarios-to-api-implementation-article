package pl.edu.pw.ee.llmresearch.domain;

import java.math.BigDecimal;

public record BasketItem(
        Long id,
        String name,
        BigDecimal price,
        Integer quantity) {
}
