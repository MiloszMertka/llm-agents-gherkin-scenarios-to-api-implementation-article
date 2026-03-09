package pl.edu.pw.ee.llmresearch.domain;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    private Long id;
    private OrderStatus status;
    private Customer customer;
    private List<OrderItem> items;
}
