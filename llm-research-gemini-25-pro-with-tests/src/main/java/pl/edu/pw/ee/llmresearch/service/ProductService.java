package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.dto.ProductRequest;
import pl.edu.pw.ee.llmresearch.dto.ProductResponse;
import pl.edu.pw.ee.llmresearch.exceptions.ProductNotFoundException;
import pl.edu.pw.ee.llmresearch.model.Product;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public ProductResponse addProduct(ProductRequest productRequest) {
        var product = new Product();
        product.setName(productRequest.name());
        product.setDescription(productRequest.description());
        product.setPrice(productRequest.price());
        product.setStock(productRequest.stock());
        var savedProduct = productRepository.save(product);
        return toProductResponse(savedProduct);
    }

    public ProductResponse updateProduct(Long productId, ProductRequest productRequest) {
        var product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
        product.setPrice(productRequest.price());
        product.setStock(productRequest.stock());
        var updatedProduct = productRepository.save(product);
        return toProductResponse(updatedProduct);
    }

    public void deleteProduct(Long productId) {
        productRepository.deleteById(productId);
    }

    public ProductResponse getProductById(Long productId) {
        return productRepository.findById(productId)
                .map(this::toProductResponse)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::toProductResponse)
                .collect(Collectors.toList());
    }

    private ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock());
    }
}
