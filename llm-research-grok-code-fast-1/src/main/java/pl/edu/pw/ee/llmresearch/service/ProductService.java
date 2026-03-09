package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.model.Product;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    public Optional<Product> updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id)
                .map(existing -> {
                    var newProduct = new Product(
                            id,
                            updatedProduct.name() != null ? updatedProduct.name() : existing.name(),
                            updatedProduct.description() != null ? updatedProduct.description()
                                    : existing.description(),
                            updatedProduct.price() != null ? updatedProduct.price() : existing.price(),
                            updatedProduct.stock() >= 0 ? updatedProduct.stock() : existing.stock());
                    return productRepository.save(newProduct);
                });
    }

    public boolean deleteProduct(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Optional<Product> getProduct(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}