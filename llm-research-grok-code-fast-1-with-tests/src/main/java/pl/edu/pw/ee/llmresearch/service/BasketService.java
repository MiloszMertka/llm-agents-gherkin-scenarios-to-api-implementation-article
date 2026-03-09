package pl.edu.pw.ee.llmresearch.service;

import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BasketService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;

    public BasketService(BasketRepository basketRepository, ProductRepository productRepository) {
        this.basketRepository = basketRepository;
        this.productRepository = productRepository;
    }

    public void addProductToBasket(Long productId, int quantity) {
        var product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (quantity > product.stock()) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        var basketItems = basketRepository.findAll();
        var existingItem = basketItems.stream()
                .filter(item -> item.product().id().equals(productId))
                .findFirst();

        List<BasketItem> updatedItems;
        if (existingItem.isPresent()) {
            var newQuantity = existingItem.get().quantity() + quantity;
            if (newQuantity > product.stock()) {
                throw new IllegalArgumentException("Insufficient stock");
            }
            updatedItems = basketItems.stream()
                    .map(item -> item.product().id().equals(productId)
                            ? new BasketItem(product, newQuantity)
                            : item)
                    .collect(Collectors.toList());
        } else {
            updatedItems = basketItems.stream()
                    .collect(Collectors.toCollection(java.util.ArrayList::new));
            updatedItems.add(new BasketItem(product, quantity));
        }
        basketRepository.saveAll(updatedItems);
    }

    public void removeProductFromBasket(Long productId) {
        var basketItems = basketRepository.findAll();
        var updatedItems = basketItems.stream()
                .filter(item -> !item.product().id().equals(productId))
                .collect(Collectors.toList());
        basketRepository.saveAll(updatedItems);
    }

    public void updateProductQuantity(Long productId, int quantity) {
        var product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (quantity > product.stock()) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        var basketItems = basketRepository.findAll();
        var updatedItems = basketItems.stream()
                .map(item -> item.product().id().equals(productId)
                        ? new BasketItem(product, quantity)
                        : item)
                .collect(Collectors.toList());
        basketRepository.saveAll(updatedItems);
    }

    public List<BasketItem> getBasketContents() {
        return basketRepository.findAll();
    }

    public BigDecimal calculateTotalPrice() {
        return basketRepository.findAll().stream()
                .map(BasketItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void clearBasket() {
        basketRepository.clear();
    }
}