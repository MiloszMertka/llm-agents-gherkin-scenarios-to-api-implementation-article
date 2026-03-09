package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.domain.OrderStatus;
import pl.edu.pw.ee.llmresearch.exception.BadRequestException;
import pl.edu.pw.ee.llmresearch.exception.NotFoundException;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public List<Order> list() {
        return orderRepository.findAll();
    }

    public Order get(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found: " + id));
    }

    public Order ship(Long id) {
        final var order = get(id);
        if (order.getStatus() == OrderStatus.SHIPPED) {
            throw new BadRequestException("Order already shipped");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Order has been cancelled and cannot be shipped");
        }
        order.setStatus(OrderStatus.SHIPPED);
        return orderRepository.save(order);
    }

    public Order cancel(Long id) {
        final var order = get(id);
        if (order.getStatus() == OrderStatus.SHIPPED) {
            throw new BadRequestException("Order cannot be cancelled");
        }
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    public Order save(Order order) {
        return orderRepository.save(order);
    }
}
