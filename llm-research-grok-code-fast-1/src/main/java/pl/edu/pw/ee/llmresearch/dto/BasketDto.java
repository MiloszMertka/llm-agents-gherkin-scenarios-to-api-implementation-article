package pl.edu.pw.ee.llmresearch.dto;

import java.util.List;

public record BasketDto(
        List<BasketItemDto> items) {
}