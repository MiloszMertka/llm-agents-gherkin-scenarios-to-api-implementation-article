package pl.edu.pw.ee.llmresearch.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.dto.OrderDto;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderMapper {
    private final CustomerMapper customerMapper;
    private final OrderItemMapper orderItemMapper;

    public OrderDto toDto(final Order order) {
        return OrderDto.builder()
                .id(order.getId())
                .customer(customerMapper.toDto(order.getCustomer()))
                .items(orderItemMapper.toDtoList(order.getItems()))
                .status(order.getStatus().name())
                .build();
    }

    public List<OrderDto> toDtoList(final List<Order> orders) {
        return orders.stream()
                .map(this::toDto)
                .toList();
    }
}
