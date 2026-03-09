package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Product;
import pl.edu.pw.ee.llmresearch.exception.NotFoundException;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repository;

    public Product add(Product product) {
        return repository.save(product);
    }

    public Product update(Product product) {
        var id = product.id();
        if (id == null)
            throw new IllegalArgumentException("Product id is required for update");
        var updated = repository.update(id, product);
        if (updated == null)
            throw new NotFoundException("Product %d not found".formatted(id));
        return updated;
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Product get(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Product %d not found".formatted(id)));
    }

    public List<Product> list() {
        return repository.findAll();
    }

    public void clear() {
        repository.clear();
    }

    public void decreaseStock(Long id, int by) {
        repository.decreaseStock(id, by);
    }
}
