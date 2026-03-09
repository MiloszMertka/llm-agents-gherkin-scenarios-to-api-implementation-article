package pl.edu.pw.ee.llmresearch.domain;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {
    private Long id; // product id
    private String name;
    private Integer quantity;
    private Double price;
}
