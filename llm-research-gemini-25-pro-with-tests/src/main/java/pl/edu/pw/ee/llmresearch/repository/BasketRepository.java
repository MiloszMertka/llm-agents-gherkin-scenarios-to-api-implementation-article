package pl.edu.pw.ee.llmresearch.repository;

import pl.edu.pw.ee.llmresearch.model.Basket;
import pl.edu.pw.ee.llmresearch.model.Product;

import java.util.Optional;

public interface BasketRepository {
    Optional<Basket> findBasket();
    void save(Basket basket);
    void addItem(Product product, Integer quantity);
    void updateItemQuantity(Long productId, Integer quantity);
    Basket getBasket();
    void clear();
}
