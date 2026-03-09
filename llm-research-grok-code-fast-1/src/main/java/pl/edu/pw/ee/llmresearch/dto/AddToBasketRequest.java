package pl.edu.pw.ee.llmresearch.dto;

public record AddToBasketRequest(
        Long productId,
        int quantity) {
}