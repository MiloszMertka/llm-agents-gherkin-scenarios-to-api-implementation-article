package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.Order;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OrderRepository {
    private final Map<Long, Order> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(100);

    public Order save(Order order) {
        var id = order.id() != null ? order.id() : idSeq.getAndIncrement();
        var normalized = new Order(id, order.customer(), order.items(), order.status());
        store.put(id, normalized);
        return normalized;
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Order> findAll() {
        return store.values().stream().sorted(Comparator.comparing(Order::id)).toList();
    }

    public void clear() {
        store.clear();
        idSeq.set(100);
    }
}
