package pl.edu.pw.ee.llmresearch.domain;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasketItem {
    private Long id; // product id
    private String name;
    private Double price;
    private Integer quantity;
}
