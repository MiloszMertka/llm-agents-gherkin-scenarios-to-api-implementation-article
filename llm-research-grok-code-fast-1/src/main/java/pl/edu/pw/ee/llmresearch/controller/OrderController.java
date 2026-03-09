package pl.edu.pw.ee.llmresearch.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.dto.OrderDto;
import pl.edu.pw.ee.llmresearch.dto.OrderItemDto;
import pl.edu.pw.ee.llmresearch.dto.ProductDto;
import pl.edu.pw.ee.llmresearch.model.Order;
import pl.edu.pw.ee.llmresearch.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        var orders = orderService.getAllOrders().stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrder(@PathVariable Long id) {
        return orderService.getOrder(id)
                .map(order -> ResponseEntity.ok(toDto(order)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/ship")
    public ResponseEntity<OrderDto> shipOrder(@PathVariable Long id) {
        return orderService.shipOrder(id)
                .map(order -> ResponseEntity.ok(toDto(order)))
                .orElse(ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderDto> cancelOrder(@PathVariable Long id) {
        return orderService.cancelOrder(id)
                .map(order -> ResponseEntity.ok(toDto(order)))
                .orElse(ResponseEntity.badRequest().build());
    }

    private OrderDto toDto(Order order) {
        var items = order.items().stream()
                .map(item -> new OrderItemDto(
                        new ProductDto(
                                item.product().id(),
                                item.product().name(),
                                item.product().description(),
                                item.product().price(),
                                item.product().stock()),
                        item.quantity(),
                        item.price()))
                .toList();
        return new OrderDto(order.id(), order.customer(), items, order.status().name(), order.createdAt());
    }
}