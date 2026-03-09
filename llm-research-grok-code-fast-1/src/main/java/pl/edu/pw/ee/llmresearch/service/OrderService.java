package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.model.Order;
import pl.edu.pw.ee.llmresearch.model.OrderStatus;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrder(Long id) {
        return orderRepository.findById(id);
    }

    public Optional<Order> shipOrder(Long id) {
        return orderRepository.findById(id)
                .filter(order -> order.status() == OrderStatus.PROCESSING)
                .map(order -> {
                    var shippedOrder = new Order(
                            order.id(),
                            order.customer(),
                            order.items(),
                            OrderStatus.SHIPPED,
                            order.createdAt());
                    return orderRepository.save(shippedOrder);
                });
    }

    public Optional<Order> cancelOrder(Long id) {
        return orderRepository.findById(id)
                .filter(order -> order.status() != OrderStatus.SHIPPED)
                .map(order -> {
                    var cancelledOrder = new Order(
                            order.id(),
                            order.customer(),
                            order.items(),
                            OrderStatus.CANCELLED,
                            order.createdAt());
                    return orderRepository.save(cancelledOrder);
                });
    }
}