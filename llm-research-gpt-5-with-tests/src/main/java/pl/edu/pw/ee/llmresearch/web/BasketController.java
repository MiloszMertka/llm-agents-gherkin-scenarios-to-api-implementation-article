package pl.edu.pw.ee.llmresearch.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.domain.BasketTotal;
import pl.edu.pw.ee.llmresearch.service.BasketService;

import java.util.List;

@RestController
@RequestMapping("/basket")
@RequiredArgsConstructor
public class BasketController {

    private final BasketService basketService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BasketItem add(@RequestBody BasketItem item) {
        return basketService.add(item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("id") Long productId) {
        basketService.remove(productId);
    }

    @PutMapping("/{id}/quantity/{quantity}")
    public BasketItem updateQuantity(@PathVariable("id") Long productId, @PathVariable int quantity) {
        return basketService.updateQuantity(productId, quantity);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear() {
        basketService.clear();
    }

    @GetMapping
    public List<BasketItem> list() {
        return basketService.list();
    }

    @GetMapping("/total")
    public BasketTotal total() {
        return basketService.total();
    }
}
