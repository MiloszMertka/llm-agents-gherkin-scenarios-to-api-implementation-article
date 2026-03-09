package pl.edu.pw.ee.llmresearch.repository;

import pl.edu.pw.ee.llmresearch.domain.Basket;

public interface BasketRepository {
    Basket getBasket();

    void clearBasket();
}
