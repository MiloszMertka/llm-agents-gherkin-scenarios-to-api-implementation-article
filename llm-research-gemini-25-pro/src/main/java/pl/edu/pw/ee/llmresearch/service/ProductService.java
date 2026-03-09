package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.dto.ProductRequest;
import pl.edu.pw.ee.llmresearch.dto.ProductUpdateRequest;
import pl.edu.pw.ee.llmresearch.model.Product;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Product addProduct(ProductRequest productRequest) {
        var product = new Product();
        product.setName(productRequest.name());
        product.setDescription(productRequest.description());
        product.setPrice(productRequest.price());
        product.setStock(productRequest.stock());
        return productRepository.save(product);
    }

    public Optional<Product> updateProduct(Long id, ProductUpdateRequest productUpdateRequest) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setPrice(productUpdateRequest.price());
                    product.setStock(productUpdateRequest.stock());
                    return productRepository.save(product);
                });
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}
