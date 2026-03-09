package pl.edu.pw.ee.llmresearch.model;

import com.fasterxml.jackson.annotation.JsonAlias;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    @JsonAlias("id")
    private Long productId;
    private String name;
    private Integer quantity;
    private BigDecimal price;
}
