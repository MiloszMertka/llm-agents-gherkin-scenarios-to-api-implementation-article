package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.dto.OrderResponse;
import pl.edu.pw.ee.llmresearch.exceptions.OrderNotFoundException;
import pl.edu.pw.ee.llmresearch.exceptions.OrderStateException;
import pl.edu.pw.ee.llmresearch.model.Order;
import pl.edu.pw.ee.llmresearch.model.OrderStatus;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toOrderResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .map(this::toOrderResponse)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
    }

    public void shipOrder(Long orderId) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

        if (order.getStatus() == OrderStatus.SHIPPED) {
            throw new OrderStateException("Order has already been shipped");
        }

        order.setStatus(OrderStatus.SHIPPED);
        orderRepository.save(order);
    }

    private OrderResponse toOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomer(),
                order.getItems(),
                order.getStatus());
    }
}
