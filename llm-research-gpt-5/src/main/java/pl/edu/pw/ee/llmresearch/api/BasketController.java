package pl.edu.pw.ee.llmresearch.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.exception.BusinessException;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;
import pl.edu.pw.ee.llmresearch.service.BasketService;

import java.util.List;

@RestController
@RequestMapping("/basket")
@RequiredArgsConstructor
public class BasketController {
    private final BasketService basketService;
    private final ProductRepository productRepository;

    @GetMapping
    public List<BasketItem> list() {
        return basketService.items();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BasketItem add(@RequestBody BasketItem item) {
        // Walidacja stanu magazynowego (jeśli produkt istnieje i ma stock)
        productRepository.findById(item.id()).ifPresent(p -> {
            if (p.stock() != null && p.stock() < item.quantity()) {
                throw new BusinessException("Insufficient stock");
            }
        });
        return basketService.add(item);
    }

    @PutMapping("/{id}/quantity/{quantity}")
    public BasketItem updateQuantity(@PathVariable Long id, @PathVariable int quantity) {
        productRepository.findById(id).ifPresent(p -> {
            if (p.stock() != null && p.stock() < quantity) {
                throw new BusinessException("Insufficient stock");
            }
        });
        return basketService.updateQuantity(id, quantity);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long id) {
        basketService.remove(id);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear() {
        basketService.clear();
    }
}
