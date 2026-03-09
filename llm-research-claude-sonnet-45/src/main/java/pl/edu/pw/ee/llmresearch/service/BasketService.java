package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Basket;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.dto.BasketDto;
import pl.edu.pw.ee.llmresearch.dto.BasketItemDto;
import pl.edu.pw.ee.llmresearch.exception.BasketItemNotFoundException;
import pl.edu.pw.ee.llmresearch.exception.InsufficientStockException;
import pl.edu.pw.ee.llmresearch.mapper.BasketMapper;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BasketService {
    private final BasketRepository basketRepository;
    private final BasketMapper basketMapper;
    private final ProductService productService;

    public void addItemToBasket(final BasketItemDto itemDto) {
        var product = productService.getProductEntityById(itemDto.getId());

        if (product.getStock() < itemDto.getQuantity()) {
            throw new InsufficientStockException(product.getId());
        }

        var basket = basketRepository.getBasket();
        var existingItem = findItemInBasket(basket, itemDto.getId());

        if (existingItem.isPresent()) {
            var item = existingItem.get();
            item.setQuantity(item.getQuantity() + itemDto.getQuantity());
        } else {
            var newItem = BasketItem.builder()
                    .id(product.getId())
                    .name(product.getName())
                    .price(product.getPrice())
                    .quantity(itemDto.getQuantity())
                    .build();
            basket.getItems().add(newItem);
        }
    }

    public void removeItemFromBasket(final Long productId) {
        var basket = basketRepository.getBasket();
        var removed = basket.getItems()
                .removeIf(item -> item.getId().equals(productId));

        if (!removed) {
            throw new BasketItemNotFoundException(productId);
        }
    }

    public void updateItemQuantity(final Long productId, final Integer quantity) {
        var basket = basketRepository.getBasket();
        var item = findItemInBasket(basket, productId)
                .orElseThrow(() -> new BasketItemNotFoundException(productId));

        var product = productService.getProductEntityById(productId);
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(productId);
        }

        item.setQuantity(quantity);
    }

    public void clearBasket() {
        basketRepository.clearBasket();
    }

    public BasketDto getBasketContents() {
        return basketMapper.toBasketDto(basketRepository.getBasket());
    }

    public List<BasketItemDto> getBasketItems() {
        return basketMapper.toDtoList(basketRepository.getBasket().getItems());
    }

    public BigDecimal calculateTotalPrice() {
        return basketRepository.getBasket().getTotalPrice();
    }

    public Basket getBasket() {
        return basketRepository.getBasket();
    }

    private java.util.Optional<BasketItem> findItemInBasket(final Basket basket, final Long productId) {
        return basket.getItems().stream()
                .filter(item -> item.getId().equals(productId))
                .findFirst();
    }
}
