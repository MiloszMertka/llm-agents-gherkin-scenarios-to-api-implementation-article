package pl.edu.pw.ee.llmresearch.service;

import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Product;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        var product = new Product(id, updatedProduct.name(), updatedProduct.description(),
                updatedProduct.price(), updatedProduct.stock());
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}