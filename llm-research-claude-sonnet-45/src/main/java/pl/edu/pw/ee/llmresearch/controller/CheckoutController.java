package pl.edu.pw.ee.llmresearch.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.dto.CheckoutRequestDto;
import pl.edu.pw.ee.llmresearch.dto.OrderConfirmationDto;
import pl.edu.pw.ee.llmresearch.service.CheckoutService;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {
    private final CheckoutService checkoutService;

    @PostMapping
    public ResponseEntity<OrderConfirmationDto> checkout(@Valid @RequestBody final CheckoutRequestDto request) {
        var confirmation = checkoutService.checkout(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(confirmation);
    }
}
