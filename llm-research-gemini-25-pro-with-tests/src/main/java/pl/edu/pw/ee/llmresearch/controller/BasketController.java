package pl.edu.pw.ee.llmresearch.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.dto.AddToBasketRequest;
import pl.edu.pw.ee.llmresearch.dto.UpdateBasketItemRequest;
import pl.edu.pw.ee.llmresearch.model.Basket;
import pl.edu.pw.ee.llmresearch.service.BasketService;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/basket")
@RequiredArgsConstructor
public class BasketController {

    private final BasketService basketService;

    @PostMapping
    public ResponseEntity<Basket> addProductToBasket(@RequestBody AddToBasketRequest request) {
        return ResponseEntity.ok(basketService.addProductToBasket(request));
    }

    @DeleteMapping("/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeProductFromBasket(@PathVariable Long productId) {
        basketService.removeProductFromBasket(productId);
    }

    @PatchMapping("/products/{productId}")
    public ResponseEntity<Basket> updateProductQuantityInBasket(@PathVariable Long productId,
            @RequestBody UpdateBasketItemRequest request) {
        return ResponseEntity.ok(basketService.updateProductQuantityInBasket(productId, request));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearBasket() {
        basketService.clearBasket();
    }

    @GetMapping
    public ResponseEntity<Basket> getBasket() {
        var basket = basketService.getBasket();
        return ResponseEntity.ok(basket);
    }

    @GetMapping("/total")
    public ResponseEntity<Map<String, BigDecimal>> getTotalPrice() {
        return ResponseEntity.ok(Map.of("total", basketService.calculateTotalPrice()));
    }
}
