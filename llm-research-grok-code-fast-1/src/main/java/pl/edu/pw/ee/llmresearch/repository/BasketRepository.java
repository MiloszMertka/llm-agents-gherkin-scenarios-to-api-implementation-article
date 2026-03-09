package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.model.Basket;
import pl.edu.pw.ee.llmresearch.model.BasketItem;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Repository
public class BasketRepository {

    private final AtomicReference<List<BasketItem>> basketItems = new AtomicReference<>(Collections.emptyList());

    public Basket getBasket() {
        return new Basket(basketItems.get());
    }

    public void saveBasket(Basket basket) {
        basketItems.set(List.copyOf(basket.items()));
    }

    public void clearBasket() {
        basketItems.set(Collections.emptyList());
    }
}