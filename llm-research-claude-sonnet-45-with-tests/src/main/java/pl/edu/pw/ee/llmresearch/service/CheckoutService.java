package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.*;
import pl.edu.pw.ee.llmresearch.exception.EmptyBasketException;
import pl.edu.pw.ee.llmresearch.exception.InsufficientStockException;
import pl.edu.pw.ee.llmresearch.exception.InvalidPaymentException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutService {
    private final BasketService basketService;
    private final ProductService productService;
    private final OrderService orderService;

    public Order checkout(ShippingDetails shippingDetails, PaymentDetails paymentDetails) {
        // Validate basket is not empty
        if (basketService.isBasketEmpty()) {
            throw new EmptyBasketException();
        }

        // Get basket contents
        final var basketItems = basketService.getBasketContents();

        // Validate stock availability for all items BEFORE validating payment
        validateStockAvailability(basketItems);

        // Validate payment details
        if (!paymentDetails.isValid()) {
            throw new InvalidPaymentException();
        }

        // Reduce stock for all products
        reduceProductStock(basketItems);

        // Convert basket items to order items
        final var orderItems = basketItems.stream()
                .map(OrderItem::fromBasketItem)
                .toList();

        // Create order
        final var order = Order.builder()
                .customer(shippingDetails.toCustomer())
                .items(orderItems)
                .status(OrderStatus.PROCESSING.getDisplayName())
                .build();

        order.setTotalAmount(order.calculateTotalAmount());

        // Save order
        final var savedOrder = orderService.createOrder(order);

        // Clear basket after successful checkout
        basketService.clearBasket();

        return savedOrder;
    }

    private void validateStockAvailability(List<BasketItem> basketItems) {
        for (final var item : basketItems) {
            if (!productService.hasStock(item.getId(), item.getQuantity())) {
                throw new InsufficientStockException(item.getId());
            }
        }
    }

    private void reduceProductStock(List<BasketItem> basketItems) {
        basketItems.forEach(item -> {
            final var product = productService.getProductById(item.getId());
            product.reduceStock(item.getQuantity());
        });
    }
}
