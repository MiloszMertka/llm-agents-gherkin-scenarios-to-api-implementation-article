package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.domain.BasketTotal;
import pl.edu.pw.ee.llmresearch.exception.BadRequestException;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BasketService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;

    public BasketItem add(BasketItem item) {
        // If product exists in catalog, validate stock
        productRepository.findById(item.getId()).ifPresent(product -> {
            final var desired = item.getQuantity() == null ? 0 : item.getQuantity();
            if (product.getStock() != null && desired > product.getStock()) {
                throw new BadRequestException("Insufficient stock");
            }
        });
        return basketRepository.add(item);
    }

    public void remove(Long productId) {
        basketRepository.removeByProductId(productId);
    }

    public List<BasketItem> list() {
        return basketRepository.findAll();
    }

    public BasketItem updateQuantity(Long productId, int quantity) {
        productRepository.findById(productId).ifPresent(product -> {
            if (product.getStock() != null && quantity > product.getStock()) {
                throw new BadRequestException("Insufficient stock");
            }
        });
        final var updated = basketRepository.updateQuantity(productId, quantity);
        if (updated == null) {
            throw new BadRequestException("Item not found in basket");
        }
        return updated;
    }

    public void clear() {
        basketRepository.clear();
    }

    public BasketTotal total() {
        final var sum = list().stream()
                .map(i -> BigDecimal.valueOf(i.getPrice()).multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
        return new BasketTotal(sum);
    }
}
