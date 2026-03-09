package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.Product;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProductRepository {
    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public Product save(Product product) {
        var id = product.id() != null ? product.id() : idSeq.getAndIncrement();
        var normalized = new Product(
                id,
                product.name(),
                product.description(),
                product.price(),
                product.stock());
        store.put(id, normalized);
        return normalized;
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Product> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Product::id))
                .toList();
    }

    public void deleteById(Long id) {
        store.remove(id);
    }

    public Product update(Long id, Product updates) {
        var existing = store.get(id);
        if (existing == null) {
            return null;
        }
        var merged = new Product(
                id,
                updates.name() != null ? updates.name() : existing.name(),
                updates.description() != null ? updates.description() : existing.description(),
                updates.price() != null ? updates.price() : existing.price(),
                updates.stock() != null ? updates.stock() : existing.stock());
        store.put(id, merged);
        return merged;
    }

    public void clear() {
        store.clear();
        idSeq.set(1);
    }

    public void decreaseStock(Long productId, int by) {
        var p = store.get(productId);
        if (p != null && p.stock() != null) {
            var newStock = Math.max(0, p.stock() - by);
            store.put(productId, new Product(p.id(), p.name(), p.description(), p.price(), newStock));
        }
    }
}
