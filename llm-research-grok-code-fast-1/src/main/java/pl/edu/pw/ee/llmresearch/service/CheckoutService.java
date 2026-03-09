package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.model.*;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final BasketRepository basketRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public Order checkout(Customer shippingDetails, String cardNumber, String expiryDate, String cvv) {
        var basket = basketRepository.getBasket();
        if (basket.items().isEmpty()) {
            throw new IllegalStateException("Basket is empty");
        }

        if (!isValidPayment(cardNumber, expiryDate, cvv)) {
            throw new IllegalArgumentException("Invalid payment details");
        }

        // Check stock and deduct
        for (var item : basket.items()) {
            var product = item.product();
            if (product.stock() < item.quantity()) {
                throw new IllegalStateException("Insufficient stock for product " + product.id());
            }
            var updatedProduct = new Product(
                    product.id(),
                    product.name(),
                    product.description(),
                    product.price(),
                    product.stock() - item.quantity());
            productRepository.save(updatedProduct);
        }

        // Create order items
        var orderItems = basket.items().stream()
                .map(item -> new OrderItem(item.product(), item.quantity(), item.product().price()))
                .collect(Collectors.toList());

        var order = new Order(null, shippingDetails, orderItems, OrderStatus.PROCESSING, LocalDateTime.now());
        var savedOrder = orderRepository.save(order);

        // Clear basket
        basketRepository.clearBasket();

        return savedOrder;
    }

    private boolean isValidPayment(String cardNumber, String expiryDate, String cvv) {
        // Simple validation: card starts with 4, 16 digits, expiry not 01/20, cvv 3
        // digits not 000
        return cardNumber != null && cardNumber.startsWith("4") && cardNumber.length() == 16 &&
                !expiryDate.equals("01/20") &&
                cvv != null && cvv.length() == 3 && !cvv.equals("000");
    }
}