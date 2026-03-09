package pl.edu.pw.ee.llmresearch.mapper;

import org.springframework.stereotype.Component;
import pl.edu.pw.ee.llmresearch.domain.OrderItem;
import pl.edu.pw.ee.llmresearch.dto.OrderItemDto;

import java.util.List;

@Component
public class OrderItemMapper {

    public OrderItem toEntity(final OrderItemDto dto) {
        return OrderItem.builder()
                .id(dto.getId())
                .name(dto.getName())
                .quantity(dto.getQuantity())
                .price(dto.getPrice())
                .build();
    }

    public OrderItemDto toDto(final OrderItem item) {
        return OrderItemDto.builder()
                .id(item.getId())
                .name(item.getName())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build();
    }

    public List<OrderItemDto> toDtoList(final List<OrderItem> items) {
        return items.stream()
                .map(this::toDto)
                .toList();
    }
}
