package pl.edu.pw.ee.llmresearch.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.dto.BasketDto;
import pl.edu.pw.ee.llmresearch.dto.BasketItemDto;
import pl.edu.pw.ee.llmresearch.service.BasketService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/basket")
@RequiredArgsConstructor
public class BasketController {
    private final BasketService basketService;

    @PostMapping("/items")
    public ResponseEntity<Void> addItemToBasket(@Valid @RequestBody final BasketItemDto itemDto) {
        basketService.addItemToBasket(itemDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeItemFromBasket(@PathVariable final Long productId) {
        basketService.removeItemFromBasket(productId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<Void> updateItemQuantity(
            @PathVariable final Long productId,
            @RequestBody final Map<String, Integer> request) {
        var quantity = request.get("quantity");
        basketService.updateItemQuantity(productId, quantity);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearBasket() {
        basketService.clearBasket();
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<BasketDto> getBasketContents() {
        var basket = basketService.getBasketContents();
        return ResponseEntity.ok(basket);
    }

    @GetMapping("/items")
    public ResponseEntity<List<BasketItemDto>> getBasketItems() {
        var items = basketService.getBasketItems();
        return ResponseEntity.ok(items);
    }

    @GetMapping("/total")
    public ResponseEntity<Map<String, BigDecimal>> getTotalPrice() {
        var totalPrice = basketService.calculateTotalPrice();
        return ResponseEntity.ok(Map.of("totalPrice", totalPrice));
    }
}
