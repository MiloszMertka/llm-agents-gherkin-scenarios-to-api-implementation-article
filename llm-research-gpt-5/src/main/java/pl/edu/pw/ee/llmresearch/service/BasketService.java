package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.exception.BusinessException;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BasketService {
    private final BasketRepository repository;

    public List<BasketItem> items() {
        return repository.findAll();
    }

    public BasketItem add(BasketItem item) {
        return repository.save(item);
    }

    public void remove(Long id) {
        repository.remove(id);
    }

    public void clear() {
        repository.clear();
    }

    public BasketItem updateQuantity(Long id, int quantity) {
        var current = repository.findAll().stream().filter(i -> i.id().equals(id)).findFirst()
                .orElseThrow(() -> new BusinessException("Item %d not in basket".formatted(id)));
        var updated = new BasketItem(current.id(), current.name(), current.price(), quantity);
        repository.save(updated);
        return updated;
    }
}
