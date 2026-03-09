package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.domain.OrderStatus;
import pl.edu.pw.ee.llmresearch.dto.OrderDto;
import pl.edu.pw.ee.llmresearch.exception.InvalidOrderStatusException;
import pl.edu.pw.ee.llmresearch.exception.OrderNotFoundException;
import pl.edu.pw.ee.llmresearch.mapper.OrderMapper;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    public Order createOrder(final Order order) {
        return orderRepository.save(order);
    }

    public OrderDto getOrderById(final Long id) {
        return orderRepository.findById(id)
                .map(orderMapper::toDto)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<OrderDto> getAllOrders() {
        return orderMapper.toDtoList(orderRepository.findAll());
    }

    public void shipOrder(final Long id) {
        var order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if (order.getStatus() == OrderStatus.SHIPPED) {
            throw new InvalidOrderStatusException("Order has already been shipped");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStatusException("Order has been cancelled and cannot be shipped");
        }

        order.setStatus(OrderStatus.SHIPPED);
        orderRepository.save(order);
    }

    public void cancelOrder(final Long id) {
        var order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if (order.getStatus() == OrderStatus.SHIPPED) {
            throw new InvalidOrderStatusException("Order cannot be cancelled as it has already been shipped");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }
}
