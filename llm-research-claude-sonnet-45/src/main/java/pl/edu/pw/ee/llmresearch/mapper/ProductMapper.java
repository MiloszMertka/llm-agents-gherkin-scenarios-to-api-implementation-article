package pl.edu.pw.ee.llmresearch.mapper;

import org.springframework.stereotype.Component;
import pl.edu.pw.ee.llmresearch.domain.Product;
import pl.edu.pw.ee.llmresearch.dto.ProductDto;

import java.util.List;

@Component
public class ProductMapper {

    public Product toEntity(final ProductDto dto) {
        return Product.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stock(dto.getStock())
                .build();
    }

    public ProductDto toDto(final Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .build();
    }

    public List<ProductDto> toDtoList(final List<Product> products) {
        return products.stream()
                .map(this::toDto)
                .toList();
    }
}
