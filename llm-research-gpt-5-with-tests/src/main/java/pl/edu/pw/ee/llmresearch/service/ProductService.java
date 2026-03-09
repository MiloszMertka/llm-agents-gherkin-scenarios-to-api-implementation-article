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

    private final ProductRepository productRepository;

    public Product create(Product product) {
        return productRepository.save(product);
    }

    public Product update(Long id, Product patch) {
        final var existing = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));

        // merge only provided fields
        if (patch.getName() != null)
            existing.setName(patch.getName());
        if (patch.getDescription() != null)
            existing.setDescription(patch.getDescription());
        if (patch.getPrice() != null)
            existing.setPrice(patch.getPrice());
        if (patch.getStock() != null)
            existing.setStock(patch.getStock());
        existing.setId(id);
        return productRepository.save(existing);
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    public Product get(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }

    public List<Product> list() {
        return productRepository.findAll();
    }
}
