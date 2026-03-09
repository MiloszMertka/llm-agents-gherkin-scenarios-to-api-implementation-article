package pl.edu.pw.ee.llmresearch.dto;

import pl.edu.pw.ee.llmresearch.model.Customer;

import java.time.LocalDateTime;
import java.util.List;

public record OrderDto(
        Long id,
        Customer customer,
        List<OrderItemDto> items,
        String status,
        LocalDateTime createdAt) {
}