package pl.edu.pw.ee.llmresearch.dto;

import java.math.BigDecimal;

public record OrderItemDto(
        ProductDto product,
        int quantity,
        BigDecimal price) {
}