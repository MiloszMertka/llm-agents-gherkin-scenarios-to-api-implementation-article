package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class BasketRepository {
    private final Map<Long, BasketItem> items = new ConcurrentHashMap<>();

    public List<BasketItem> findAll() {
        return items.values().stream().sorted(Comparator.comparing(BasketItem::id)).toList();
    }

    public BasketItem save(BasketItem item) {
        items.put(item.id(), item);
        return item;
    }

    public void remove(Long id) {
        items.remove(id);
    }

    public void clear() {
        items.clear();
    }

    public BigDecimal total() {
        return items.values().stream()
                .map(i -> i.price().multiply(BigDecimal.valueOf(i.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
