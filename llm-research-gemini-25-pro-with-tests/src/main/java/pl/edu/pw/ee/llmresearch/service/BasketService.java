package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.dto.AddToBasketRequest;
import pl.edu.pw.ee.llmresearch.dto.UpdateBasketItemRequest;
import pl.edu.pw.ee.llmresearch.exceptions.EmptyBasketException;
import pl.edu.pw.ee.llmresearch.model.Basket;
import pl.edu.pw.ee.llmresearch.model.Product;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class BasketService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;

    public Basket addProductToBasket(AddToBasketRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (product.getQuantityAvailable() < request.quantity()) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        basketRepository.addItem(product, request.quantity());
        return basketRepository.getBasket();
    }

    public void removeProductFromBasket(Long productId) {
        var basket = basketRepository.getBasket();
        basket.removeItem(productId);
        basketRepository.save(basket);
    }

    public Basket updateProductQuantityInBasket(Long productId, UpdateBasketItemRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (product.getQuantityAvailable() < request.quantity()) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        basketRepository.updateItemQuantity(productId, request.quantity());
        return basketRepository.getBasket();
    }

    public void clearBasket() {
        basketRepository.clear();
    }

    public Basket getBasket() {
        return basketRepository.getBasket();
    }

    public BigDecimal calculateTotalPrice() {
        var basket = basketRepository.getBasket();
        if (basket.getItems().isEmpty()) {
            throw new EmptyBasketException("Basket is empty");
        }
        return basket.getItems().stream()
                .map(item -> {
                    var product = productRepository.findById(item.getProductId()).orElseThrow(
                            () -> new IllegalArgumentException("Product not found for ID: " + item.getProductId()));
                    return product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
