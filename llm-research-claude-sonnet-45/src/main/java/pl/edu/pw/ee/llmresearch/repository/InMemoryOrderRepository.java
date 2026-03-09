package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.Order;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(100);

    @Override
    public Order save(final Order order) {
        if (order.getId() == null) {
            order.setId(idGenerator.getAndIncrement());
        } else {
            // If ID is provided, ensure idGenerator is ahead of it
            if (order.getId() >= idGenerator.get()) {
                idGenerator.set(order.getId() + 1);
            }
        }
        orders.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(final Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }
}
