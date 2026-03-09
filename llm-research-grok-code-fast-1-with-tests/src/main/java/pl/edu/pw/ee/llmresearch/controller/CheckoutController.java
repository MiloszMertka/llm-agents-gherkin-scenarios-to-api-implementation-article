package pl.edu.pw.ee.llmresearch.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.domain.Customer;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.domain.PaymentDetails;
import pl.edu.pw.ee.llmresearch.service.CheckoutService;

@RestController
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<Order> checkout(@RequestBody CheckoutRequest request) {
        try {
            var order = checkoutService.checkout(request.customer(), request.paymentDetails());
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    public record CheckoutRequest(Customer customer, PaymentDetails paymentDetails) {
    }
}