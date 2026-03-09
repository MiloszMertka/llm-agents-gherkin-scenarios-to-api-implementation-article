package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.dto.BasketItemRequest;
import pl.edu.pw.ee.llmresearch.model.Basket;
import pl.edu.pw.ee.llmresearch.model.BasketItem;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BasketService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;

    public Optional<Basket> addProductToBasket(BasketItemRequest basketItemRequest) {
        var productOpt = productRepository.findById(basketItemRequest.productId());
        if (productOpt.isEmpty() || productOpt.get().getStock() < basketItemRequest.quantity()) {
            return Optional.empty();
        }

        var basket = basketRepository.findBasket().orElse(new Basket());
        basket.getItems().stream()
                .filter(item -> item.getId().equals(basketItemRequest.productId()))
                .findFirst()
                .ifPresentOrElse(
                        item -> item.setQuantity(item.getQuantity() + basketItemRequest.quantity()),
                        () -> {
                            var product = productOpt.get();
                            var basketItem = new BasketItem(product.getId(), product.getName(),
                                    basketItemRequest.quantity());
                            basket.getItems().add(basketItem);
                        });
        return Optional.of(basketRepository.save(basket));
    }

    public Optional<Basket> removeProductFromBasket(Long productId) {
        var basket = basketRepository.findBasket().orElse(new Basket());
        basket.getItems().removeIf(item -> item.getId().equals(productId));
        return Optional.of(basketRepository.save(basket));
    }

    public Optional<Basket> updateProductQuantityInBasket(Long productId, int quantity) {
        var productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty() || productOpt.get().getStock() < quantity) {
            return Optional.empty();
        }

        var basket = basketRepository.findBasket().orElse(new Basket());
        basket.getItems().stream()
                .filter(item -> item.getId().equals(productId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(quantity));
        return Optional.of(basketRepository.save(basket));
    }

    public void clearBasket() {
        basketRepository.clear();
    }

    public Optional<Basket> getBasket() {
        return basketRepository.findBasket();
    }
}
