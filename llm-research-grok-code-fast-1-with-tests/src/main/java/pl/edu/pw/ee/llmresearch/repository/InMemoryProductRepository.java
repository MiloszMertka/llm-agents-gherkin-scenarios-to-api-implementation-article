package pl.edu.pw.ee.llmresearch.repository;

import org.springframework.stereotype.Repository;
import pl.edu.pw.ee.llmresearch.domain.Product;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final ConcurrentHashMap<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Product save(Product product) {
        var id = product.id() != null ? product.id() : idGenerator.getAndIncrement();
        var savedProduct = new Product(id, product.name(), product.description(), product.price(), product.stock());
        products.put(id, savedProduct);
        return savedProduct;
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(products.values());
    }

    @Override
    public void deleteById(Long id) {
        products.remove(id);
    }

    @Override
    public void clear() {
        products.clear();
        idGenerator.set(1);
    }
}