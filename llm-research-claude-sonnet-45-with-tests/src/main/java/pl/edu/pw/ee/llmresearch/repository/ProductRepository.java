package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.Product;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProductRepository {
    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idGenerator.getAndIncrement());
        } else {
            // If product with this ID exists, update it
            if (products.containsKey(product.getId())) {
                final var existing = products.get(product.getId());
                // Update only non-null fields
                if (product.getName() != null)
                    existing.setName(product.getName());
                if (product.getDescription() != null)
                    existing.setDescription(product.getDescription());
                if (product.getPrice() != null)
                    existing.setPrice(product.getPrice());
                if (product.getStock() != null)
                    existing.setStock(product.getStock());
                return existing;
            }
            // Ensure the ID generator is at least as high as the manually set ID
            idGenerator.updateAndGet(current -> Math.max(current, product.getId() + 1));
        }
        products.put(product.getId(), product);
        return product;
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    public void deleteById(Long id) {
        products.remove(id);
    }

    public boolean existsById(Long id) {
        return products.containsKey(id);
    }

    public void clear() {
        products.clear();
        idGenerator.set(1);
    }
}
