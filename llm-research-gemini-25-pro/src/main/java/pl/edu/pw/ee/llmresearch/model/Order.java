package pl.edu.pw.ee.llmresearch.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private Long id;
    private Customer customer;
    private List<BasketItem> items;
    private OrderStatus status;
}
