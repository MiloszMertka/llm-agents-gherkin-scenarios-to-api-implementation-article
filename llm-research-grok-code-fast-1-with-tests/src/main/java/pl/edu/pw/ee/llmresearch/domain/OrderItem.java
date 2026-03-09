package pl.edu.pw.ee.llmresearch.domain;

import java.math.BigDecimal;

public record OrderItem(
        Long productId,
        String productName,
        int quantity,
        BigDecimal price) {
    public BigDecimal getTotalPrice() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}