package pl.edu.pw.ee.llmresearch.repository;

import pl.edu.pw.ee.llmresearch.domain.BasketItem;

import java.util.List;

public interface BasketRepository {
    BasketItem add(BasketItem item);

    void removeByProductId(Long productId);

    List<BasketItem> findAll();

    BasketItem updateQuantity(Long productId, int quantity);

    void clear();
}
