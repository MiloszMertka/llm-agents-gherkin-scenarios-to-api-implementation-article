package pl.edu.pw.ee.llmresearch.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.dto.AddToBasketRequest;
import pl.edu.pw.ee.llmresearch.dto.BasketDto;
import pl.edu.pw.ee.llmresearch.dto.BasketItemDto;
import pl.edu.pw.ee.llmresearch.dto.UpdateBasketQuantityRequest;
import pl.edu.pw.ee.llmresearch.service.BasketService;

@RestController
@RequestMapping("/basket")
@RequiredArgsConstructor
public class BasketController {

    private final BasketService basketService;

    @PostMapping
    public ResponseEntity<Void> addToBasket(@RequestBody AddToBasketRequest request) {
        return basketService.addToBasket(request.productId(), request.quantity())
                ? ResponseEntity.ok().build()
                : ResponseEntity.badRequest().build();
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromBasket(@PathVariable Long productId) {
        return basketService.removeFromBasket(productId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/{productId}")
    public ResponseEntity<Void> updateQuantity(@PathVariable Long productId,
            @RequestBody UpdateBasketQuantityRequest request) {
        return basketService.updateQuantity(productId, request.quantity())
                ? ResponseEntity.ok().build()
                : ResponseEntity.badRequest().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearBasket() {
        basketService.clearBasket();
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<BasketDto> getBasket() {
        var basket = basketService.getBasket();
        var items = basket.items().stream()
                .map(item -> new BasketItemDto(
                        new pl.edu.pw.ee.llmresearch.dto.ProductDto(
                                item.product().id(),
                                item.product().name(),
                                item.product().description(),
                                item.product().price(),
                                item.product().stock()),
                        item.quantity()))
                .toList();
        return ResponseEntity.ok(new BasketDto(items));
    }
}