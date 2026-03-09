package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.model.Order;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OrderRepository {

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(101); // starting from 101 as in features

    public Order save(Order order) {
        var id = order.id() != null ? order.id() : idGenerator.getAndIncrement();
        var savedOrder = new Order(id, order.customer(), order.items(), order.status(), order.createdAt());
        orders.put(id, savedOrder);
        return savedOrder;
    }

    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }

    public void deleteById(Long id) {
        orders.remove(id);
    }

    public boolean existsById(Long id) {
        return orders.containsKey(id);
    }
}