package pl.edu.pw.ee.llmresearch.repository;

import pl.edu.pw.ee.llmresearch.domain.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);

    Optional<Order> findById(Long id);

    List<Order> findAll();

    void clear();
}
