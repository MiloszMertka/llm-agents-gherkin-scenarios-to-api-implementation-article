package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.domain.OrderItem;
import pl.edu.pw.ee.llmresearch.domain.OrderStatus;
import pl.edu.pw.ee.llmresearch.dto.OrderDto;
import pl.edu.pw.ee.llmresearch.mapper.CustomerMapper;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;

import java.util.Collections;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TestDataService {
    private final OrderRepository orderRepository;
    private final CustomerMapper customerMapper;

    public void seedOrder(final OrderDto orderDto) {
        var customer = customerMapper.toEntity(orderDto.getCustomer());

        var items = Optional.ofNullable(orderDto.getItems())
                .orElse(Collections.emptyList())
                .stream()
                .map(itemDto -> OrderItem.builder()
                        .id(itemDto.getId())
                        .name(itemDto.getName())
                        .quantity(itemDto.getQuantity())
                        .price(itemDto.getPrice())
                        .build())
                .toList();

        var order = Order.builder()
                .id(orderDto.getId())
                .customer(customer)
                .items(items)
                .status(OrderStatus.valueOf(orderDto.getStatus().toUpperCase()))
                .build();

        orderRepository.save(order);
    }
}
