package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.Order;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryOrderRepository implements OrderRepository {

    private final ConcurrentHashMap<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(101); // Start from 101 as in features

    @Override
    public Order save(Order order) {
        var id = order.id() != null ? order.id() : idGenerator.getAndIncrement();
        var savedOrder = new Order(id, order.customer(), order.items(), order.status(), order.totalPrice());
        orders.put(id, savedOrder);
        return savedOrder;
    }

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }

    @Override
    public void clear() {
        orders.clear();
        idGenerator.set(101);
    }
}