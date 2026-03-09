package pl.edu.pw.ee.llmresearch.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.pw.ee.llmresearch.dto.CheckoutRequest;
import pl.edu.pw.ee.llmresearch.dto.OrderResponse;
import pl.edu.pw.ee.llmresearch.service.CheckoutService;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping
    public ResponseEntity<OrderResponse> checkout(@RequestBody CheckoutRequest checkoutRequest) {
        try {
            return ResponseEntity.ok(checkoutService.checkout(checkoutRequest));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new OrderResponse(null, null, e.getMessage()));
        }
    }
}
