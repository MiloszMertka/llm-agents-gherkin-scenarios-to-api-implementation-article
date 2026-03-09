package pl.edu.pw.ee.llmresearch.domain;

import java.math.BigDecimal;

public record Product(
        Long id,
        String name,
        String description,
        BigDecimal price,
        int stock) {
}