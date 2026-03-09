package pl.edu.pw.ee.llmresearch.domain;

import java.math.BigDecimal;

public record BasketItem(
        Product product,
        int quantity) {
    public BigDecimal getTotalPrice() {
        return product.price().multiply(BigDecimal.valueOf(quantity));
    }
}