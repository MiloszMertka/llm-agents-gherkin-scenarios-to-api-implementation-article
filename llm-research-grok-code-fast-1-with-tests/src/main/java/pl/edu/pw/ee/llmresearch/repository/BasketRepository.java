package pl.edu.pw.ee.llmresearch.repository;

import pl.edu.pw.ee.llmresearch.domain.BasketItem;

import java.util.List;

public interface BasketRepository {
    List<BasketItem> findAll();

    void saveAll(List<BasketItem> items);

    void clear();
}