package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.model.Basket;
import pl.edu.pw.ee.llmresearch.model.BasketItem;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BasketService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;

    public Basket getBasket() {
        return basketRepository.getBasket();
    }

    public boolean addToBasket(Long productId, int quantity) {
        var productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty() || productOpt.get().stock() < quantity) {
            return false;
        }
        var basket = basketRepository.getBasket();
        var existingItem = basket.items().stream()
                .filter(item -> item.product().id().equals(productId))
                .findFirst();

        List<BasketItem> newItems;
        if (existingItem.isPresent()) {
            newItems = basket.items().stream()
                    .map(item -> item.product().id().equals(productId)
                            ? new BasketItem(item.product(), item.quantity() + quantity)
                            : item)
                    .collect(Collectors.toList());
        } else {
            var newItem = new BasketItem(productOpt.get(), quantity);
            newItems = List.of(basket.items(), List.of(newItem)).stream()
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
        }
        basketRepository.saveBasket(new Basket(newItems));
        return true;
    }

    public boolean removeFromBasket(Long productId) {
        var basket = basketRepository.getBasket();
        var newItems = basket.items().stream()
                .filter(item -> !item.product().id().equals(productId))
                .collect(Collectors.toList());
        if (newItems.size() < basket.items().size()) {
            basketRepository.saveBasket(new Basket(newItems));
            return true;
        }
        return false;
    }

    public boolean updateQuantity(Long productId, int quantity) {
        if (quantity <= 0) {
            return removeFromBasket(productId);
        }
        var productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty() || productOpt.get().stock() < quantity) {
            return false;
        }
        var basket = basketRepository.getBasket();
        var newItems = basket.items().stream()
                .map(item -> item.product().id().equals(productId)
                        ? new BasketItem(item.product(), quantity)
                        : item)
                .collect(Collectors.toList());
        basketRepository.saveBasket(new Basket(newItems));
        return true;
    }

    public void clearBasket() {
        basketRepository.clearBasket();
    }
}