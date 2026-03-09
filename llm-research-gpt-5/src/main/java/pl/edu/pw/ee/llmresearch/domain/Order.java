package pl.edu.pw.ee.llmresearch.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Order(
        Long id,
        Customer customer,
        List<OrderItem> items,
        OrderStatus status) {
}
