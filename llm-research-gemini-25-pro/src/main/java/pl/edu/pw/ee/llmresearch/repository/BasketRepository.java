package pl.edu.pw.ee.llmresearch.repository;

import pl.edu.pw.ee.llmresearch.model.Basket;

import java.util.Optional;

public interface BasketRepository {
    Basket save(Basket basket);

    Optional<Basket> findBasket();

    void clear();
}
