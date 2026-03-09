package pl.edu.pw.ee.llmresearch.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.edu.pw.ee.llmresearch.dto.CreateProductRequest;
import pl.edu.pw.ee.llmresearch.dto.ProductDto;
import pl.edu.pw.ee.llmresearch.dto.UpdateProductRequest;
import pl.edu.pw.ee.llmresearch.model.Product;
import pl.edu.pw.ee.llmresearch.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductDto> addProduct(@RequestBody CreateProductRequest request) {
        var product = new Product(null, request.name(), request.description(), request.price(), request.stock());
        var saved = productService.addProduct(product);
        return ResponseEntity.ok(toDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @RequestBody UpdateProductRequest request) {
        var updatedProduct = new Product(null, request.name(), request.description(), request.price(), request.stock());
        return productService.updateProduct(id, updatedProduct)
                .map(p -> ResponseEntity.ok(toDto(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id) ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable Long id) {
        return productService.getProduct(id)
                .map(p -> ResponseEntity.ok(toDto(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        var products = productService.getAllProducts().stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(products);
    }

    private ProductDto toDto(Product product) {
        return new ProductDto(product.id(), product.name(), product.description(), product.price(), product.stock());
    }
}