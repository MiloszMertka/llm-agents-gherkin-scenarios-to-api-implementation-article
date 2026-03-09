package pl.edu.pw.ee.llmresearch.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("customer")
    private Customer customer;

    @JsonProperty("items")
    private List<OrderItem> items;

    @JsonProperty("status")
    private String status;

    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;

    public OrderStatus getOrderStatus() {
        if (status == null) {
            return OrderStatus.PROCESSING;
        }
        return switch (status) {
            case "Shipped" -> OrderStatus.SHIPPED;
            case "Cancelled" -> OrderStatus.CANCELLED;
            default -> OrderStatus.PROCESSING;
        };
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.status = orderStatus.getDisplayName();
    }

    public void ship() {
        final var currentStatus = getOrderStatus();
        if (currentStatus == OrderStatus.SHIPPED) {
            throw new IllegalStateException("Order already shipped");
        }
        if (currentStatus == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order has been cancelled and cannot be shipped");
        }
        setOrderStatus(OrderStatus.SHIPPED);
    }

    public void cancel() {
        final var currentStatus = getOrderStatus();
        if (currentStatus == OrderStatus.SHIPPED) {
            throw new IllegalStateException("Order cannot be cancelled as it has already been shipped");
        }
        if (currentStatus == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order has already been cancelled");
        }
        setOrderStatus(OrderStatus.CANCELLED);
    }

    public BigDecimal calculateTotalAmount() {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(OrderItem::calculateSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
