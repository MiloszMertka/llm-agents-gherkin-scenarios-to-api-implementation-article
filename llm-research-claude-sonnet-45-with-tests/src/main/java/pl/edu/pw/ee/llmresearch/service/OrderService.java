package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.domain.OrderStatus;
import pl.edu.pw.ee.llmresearch.exception.InvalidOrderStateException;
import pl.edu.pw.ee.llmresearch.exception.OrderNotFoundException;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    public Order createOrder(Order order) {
        if (order.getStatus() == null) {
            order.setOrderStatus(OrderStatus.PROCESSING);
        }
        return orderRepository.save(order);
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order shipOrder(Long id) {
        final var order = getOrderById(id);

        try {
            order.ship();
            return orderRepository.save(order);
        } catch (IllegalStateException e) {
            throw new InvalidOrderStateException(e.getMessage());
        }
    }

    public Order cancelOrder(Long id) {
        final var order = getOrderById(id);

        try {
            order.cancel();
            return orderRepository.save(order);
        } catch (IllegalStateException e) {
            throw new InvalidOrderStateException(e.getMessage());
        }
    }
}
