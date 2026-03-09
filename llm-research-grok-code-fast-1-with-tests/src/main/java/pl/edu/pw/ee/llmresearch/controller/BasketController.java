package pl.edu.pw.ee.llmresearch.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.service.BasketService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/basket")
public class BasketController {

    private final BasketService basketService;

    public BasketController(BasketService basketService) {
        this.basketService = basketService;
    }

    @PostMapping("/add")
    public ResponseEntity<Void> addProduct(@RequestBody Map<String, Object> request) {
        var productId = Long.valueOf(request.get("id").toString());
        var quantity = Integer.valueOf(request.get("quantity").toString());
        try {
            basketService.addProductToBasket(productId, quantity);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<Void> removeProduct(@PathVariable Long productId) {
        basketService.removeProductFromBasket(productId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update/{productId}")
    public ResponseEntity<Void> updateQuantity(@PathVariable Long productId,
            @RequestBody Map<String, Integer> request) {
        var quantity = request.get("quantity");
        try {
            basketService.updateProductQuantity(productId, quantity);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<BasketItem>> getBasket() {
        return ResponseEntity.ok(basketService.getBasketContents());
    }

    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getTotalPrice() {
        return ResponseEntity.ok(basketService.calculateTotalPrice());
    }

    @DeleteMapping
    public ResponseEntity<Void> clearBasket() {
        basketService.clearBasket();
        return ResponseEntity.ok().build();
    }
}