package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import org.springframework.web.context.annotation.SessionScope;
import pl.edu.pw.ee.llmresearch.model.Basket;

import java.util.Optional;

@Repository
@SessionScope
public class InMemoryBasketRepository implements BasketRepository {

    private Basket basket = new Basket();

    @Override
    public Basket save(Basket basket) {
        this.basket = basket;
        return this.basket;
    }

    @Override
    public Optional<Basket> findBasket() {
        return Optional.of(basket);
    }

    @Override
    public void clear() {
        this.basket = new Basket();
    }
}
