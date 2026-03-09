package pl.edu.pw.ee.llmresearch.repository.inmemory;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryOrderRepository implements OrderRepository {

    private final Map<Long, Order> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(100);

    @Override
    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(idSeq.getAndIncrement());
        }
        storage.put(order.getId(), clone(order));
        return clone(order);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(storage.get(id)).map(this::clone);
    }

    @Override
    public List<Order> findAll() {
        return storage.values().stream().map(this::clone).toList();
    }

    @Override
    public void clear() {
        storage.clear();
        idSeq.set(100);
    }

    private Order clone(Order o) {
        return Order.builder()
                .id(o.getId())
                .status(o.getStatus())
                .customer(o.getCustomer())
                .items(o.getItems() == null ? null : o.getItems().stream().toList())
                .build();
    }
}
