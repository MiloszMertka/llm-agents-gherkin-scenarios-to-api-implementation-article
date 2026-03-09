package pl.edu.pw.ee.llmresearch.mapper;

import org.springframework.stereotype.Component;
import pl.edu.pw.ee.llmresearch.domain.Basket;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.dto.BasketDto;
import pl.edu.pw.ee.llmresearch.dto.BasketItemDto;

import java.util.List;

@Component
public class BasketMapper {

    public BasketItem toEntity(final BasketItemDto dto) {
        return BasketItem.builder()
                .id(dto.getId())
                .name(dto.getName())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .build();
    }

    public BasketItemDto toDto(final BasketItem item) {
        return BasketItemDto.builder()
                .id(item.getId())
                .name(item.getName())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .build();
    }

    public BasketDto toBasketDto(final Basket basket) {
        return BasketDto.builder()
                .items(toDtoList(basket.getItems()))
                .totalPrice(basket.getTotalPrice())
                .build();
    }

    public List<BasketItemDto> toDtoList(final List<BasketItem> items) {
        return items.stream()
                .map(this::toDto)
                .toList();
    }
}
