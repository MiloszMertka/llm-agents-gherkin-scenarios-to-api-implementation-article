package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.domain.OrderStatus;
import pl.edu.pw.ee.llmresearch.exception.BusinessException;
import pl.edu.pw.ee.llmresearch.exception.NotFoundException;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository repository;

    public List<Order> list() {
        return repository.findAll();
    }

    public Order get(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Order %d not found".formatted(id)));
    }

    public Order save(Order order) {
        return repository.save(order);
    }

    public Order ship(Long id) {
        var order = get(id);
        if (order.status() == OrderStatus.Shipped)
            throw new BusinessException("Order already shipped");
        if (order.status() == OrderStatus.Cancelled)
            throw new BusinessException("Order has been cancelled and cannot be shipped");
        var updated = new Order(order.id(), order.customer(), order.items(), OrderStatus.Shipped);
        return repository.save(updated);
    }

    public Order cancel(Long id) {
        var order = get(id);
        if (order.status() == OrderStatus.Shipped)
            throw new BusinessException("Order cannot be cancelled as it has already been shipped");
        if (order.status() == OrderStatus.Cancelled)
            return order;
        var updated = new Order(order.id(), order.customer(), order.items(), OrderStatus.Cancelled);
        return repository.save(updated);
    }

    public void clear() {
        repository.clear();
    }
}
