package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.Basket;

import java.util.ArrayList;

@Repository
public class InMemoryBasketRepository implements BasketRepository {
    private Basket basket = new Basket();

    public InMemoryBasketRepository() {
        basket.setItems(new ArrayList<>());
    }

    @Override
    public Basket getBasket() {
        return basket;
    }

    @Override
    public void clearBasket() {
        basket.getItems().clear();
    }
}
