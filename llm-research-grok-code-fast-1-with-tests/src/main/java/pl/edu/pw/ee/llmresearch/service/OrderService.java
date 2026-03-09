package pl.edu.pw.ee.llmresearch.service;

import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.domain.OrderStatus;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Order shipOrder(Long id) {
        var order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        if (order.status() != OrderStatus.PROCESSING) {
            throw new IllegalArgumentException("Order cannot be shipped");
        }
        var updatedOrder = new Order(order.id(), order.customer(), order.items(), OrderStatus.SHIPPED,
                order.totalPrice());
        return orderRepository.save(updatedOrder);
    }

    public Order cancelOrder(Long id) {
        var order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        if (order.status() != OrderStatus.PROCESSING) {
            throw new IllegalArgumentException("Order cannot be cancelled");
        }
        var updatedOrder = new Order(order.id(), order.customer(), order.items(), OrderStatus.CANCELLED,
                order.totalPrice());
        return orderRepository.save(updatedOrder);
    }
}