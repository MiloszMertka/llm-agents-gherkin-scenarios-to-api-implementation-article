package pl.edu.pw.ee.llmresearch.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.dto.CheckoutRequest;
import pl.edu.pw.ee.llmresearch.dto.OrderDto;
import pl.edu.pw.ee.llmresearch.dto.OrderItemDto;
import pl.edu.pw.ee.llmresearch.dto.ProductDto;
import pl.edu.pw.ee.llmresearch.model.Order;
import pl.edu.pw.ee.llmresearch.service.CheckoutService;

@RestController
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping
    public ResponseEntity<OrderDto> checkout(@RequestBody CheckoutRequest request) {
        try {
            var order = checkoutService.checkout(
                    request.shippingDetails(),
                    request.paymentDetails().cardNumber(),
                    request.paymentDetails().expiryDate(),
                    request.paymentDetails().cvv());
            return ResponseEntity.ok(toDto(order));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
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