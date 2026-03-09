package pl.edu.pw.ee.llmresearch.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.dto.BasketTotalResponse;
import pl.edu.pw.ee.llmresearch.service.BasketService;

import java.util.List;

@RestController
@RequestMapping("/basket")
@RequiredArgsConstructor
public class BasketController {
    private final BasketService basketService;

    @PostMapping
    public ResponseEntity<BasketItem> addItemToBasket(@RequestBody BasketItem item) {
        final var added = basketService.addItemToBasket(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(added);
    }

    @GetMapping
    public ResponseEntity<List<BasketItem>> getBasketContents() {
        final var items = basketService.getBasketContents();
        return ResponseEntity.ok(items);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeItemFromBasket(@PathVariable Long id) {
        basketService.removeItemFromBasket(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/quantity/{quantity}")
    public ResponseEntity<BasketItem> updateItemQuantity(
            @PathVariable Long id,
            @PathVariable int quantity) {
        final var updated = basketService.updateItemQuantity(id, quantity);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping
    public ResponseEntity<Void> clearBasket() {
        basketService.clearBasket();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/total")
    public ResponseEntity<BasketTotalResponse> getBasketTotal() {
        final var total = basketService.calculateTotal();
        return ResponseEntity.ok(new BasketTotalResponse(total.doubleValue()));
    }
}
