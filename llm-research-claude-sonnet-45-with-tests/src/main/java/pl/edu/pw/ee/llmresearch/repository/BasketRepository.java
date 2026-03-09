package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class BasketRepository {
    private final Map<Long, BasketItem> basketItems = new ConcurrentHashMap<>();

    public BasketItem save(BasketItem item) {
        basketItems.put(item.getId(), item);
        return item;
    }

    public Optional<BasketItem> findById(Long id) {
        return Optional.ofNullable(basketItems.get(id));
    }

    public List<BasketItem> findAll() {
        return new ArrayList<>(basketItems.values());
    }

    public void deleteById(Long id) {
        basketItems.remove(id);
    }

    public void clear() {
        basketItems.clear();
    }

    public boolean isEmpty() {
        return basketItems.isEmpty();
    }

    public int size() {
        return basketItems.size();
    }
}
