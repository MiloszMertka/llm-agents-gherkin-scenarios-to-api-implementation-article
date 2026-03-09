package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.model.Basket;
import pl.edu.pw.ee.llmresearch.model.BasketItem;
import pl.edu.pw.ee.llmresearch.model.Product;

import java.util.Optional;

@Repository
public class InMemoryBasketRepository implements BasketRepository {
    private Basket basket = new Basket();

    @Override
    public Optional<Basket> findBasket() {
        return Optional.of(basket);
    }

    @Override
    public void save(Basket basket) {
        this.basket = basket;
    }

    @Override
    public void addItem(Product product, Integer quantity) {
        basket.addItem(new BasketItem(product.getId(), quantity, product.getPrice()));
    }

    @Override
    public void updateItemQuantity(Long productId, Integer quantity) {
        basket.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(quantity));
    }

    @Override
    public Basket getBasket() {
        return basket;
    }

    @Override
    public void clear() {
        this.basket = new Basket();
    }
}
