package pl.edu.pw.ee.llmresearch.dto;

import pl.edu.pw.ee.llmresearch.model.Customer;
import pl.edu.pw.ee.llmresearch.model.OrderItem;
import pl.edu.pw.ee.llmresearch.model.OrderStatus;

import java.util.List;

public record OrderResponse(Long id, Customer customer, List<OrderItem> items, OrderStatus status) {
}
