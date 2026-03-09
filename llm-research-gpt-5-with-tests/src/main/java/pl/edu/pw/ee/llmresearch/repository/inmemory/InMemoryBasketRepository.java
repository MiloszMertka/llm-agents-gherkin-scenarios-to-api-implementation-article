package pl.edu.pw.ee.llmresearch.repository.inmemory;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryBasketRepository implements BasketRepository {

    private final ConcurrentMap<Long, BasketItem> items = new ConcurrentHashMap<>();

    @Override
    public BasketItem add(BasketItem item) {
        items.merge(item.getId(), clone(item), (oldItem, newItem) -> {
            final var updated = clone(oldItem);
            updated.setQuantity(oldItem.getQuantity() + newItem.getQuantity());
            return updated;
        });
        return clone(items.get(item.getId()));
    }

    @Override
    public void removeByProductId(Long productId) {
        items.remove(productId);
    }

    @Override
    public List<BasketItem> findAll() {
        return new ArrayList<>(items.values()).stream().map(this::clone).toList();
    }

    @Override
    public BasketItem updateQuantity(Long productId, int quantity) {
        items.computeIfPresent(productId, (id, existing) -> {
            final var updated = clone(existing);
            updated.setQuantity(quantity);
            return updated;
        });
        return items.get(productId) == null ? null : clone(items.get(productId));
    }

    @Override
    public void clear() {
        items.clear();
    }

    private BasketItem clone(BasketItem i) {
        return BasketItem.builder()
                .id(i.getId())
                .name(i.getName())
                .price(i.getPrice())
                .quantity(i.getQuantity())
                .build();
    }
}
