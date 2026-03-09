package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class InMemoryBasketRepository implements BasketRepository {

    private final List<BasketItem> basketItems = new CopyOnWriteArrayList<>();

    @Override
    public List<BasketItem> findAll() {
        return List.copyOf(basketItems);
    }

    @Override
    public void saveAll(List<BasketItem> items) {
        basketItems.clear();
        basketItems.addAll(items);
    }

    @Override
    public void clear() {
        basketItems.clear();
    }
}