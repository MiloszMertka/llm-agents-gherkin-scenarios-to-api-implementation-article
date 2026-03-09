package pl.edu.pw.ee.llmresearch.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.dto.BasketItemRequest;
import pl.edu.pw.ee.llmresearch.model.Basket;
import pl.edu.pw.ee.llmresearch.service.BasketService;

@RestController
@RequestMapping("/api/basket")
@RequiredArgsConstructor
public class BasketController {

    private final BasketService basketService;

    @PostMapping
    public ResponseEntity<Basket> addProductToBasket(@RequestBody BasketItemRequest basketItemRequest) {
        return basketService.addProductToBasket(basketItemRequest)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.badRequest().build());
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Basket> removeProductFromBasket(@PathVariable Long productId) {
        return basketService.removeProductFromBasket(productId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{productId}")
    public ResponseEntity<Basket> updateProductQuantityInBasket(@PathVariable Long productId,
            @RequestParam int quantity) {
        return basketService.updateProductQuantityInBasket(productId, quantity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.badRequest().build());
    }

    @DeleteMapping
    public ResponseEntity<Void> clearBasket() {
        basketService.clearBasket();
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Basket> getBasket() {
        return basketService.getBasket()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
