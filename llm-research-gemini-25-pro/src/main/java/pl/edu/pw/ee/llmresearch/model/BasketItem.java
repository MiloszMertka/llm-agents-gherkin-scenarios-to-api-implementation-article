package pl.edu.pw.ee.llmresearch.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BasketItem {
    private Long id;
    private String name;
    private Integer quantity;
}
