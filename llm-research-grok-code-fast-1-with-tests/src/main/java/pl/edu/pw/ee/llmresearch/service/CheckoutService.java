package pl.edu.pw.ee.llmresearch.service;

import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.BasketItem;
import pl.edu.pw.ee.llmresearch.domain.Customer;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.domain.OrderItem;
import pl.edu.pw.ee.llmresearch.domain.OrderStatus;
import pl.edu.pw.ee.llmresearch.domain.PaymentDetails;
import pl.edu.pw.ee.llmresearch.domain.Product;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Service
public class CheckoutService {

    private final BasketRepository basketRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public CheckoutService(BasketRepository basketRepository, OrderRepository orderRepository,
            ProductRepository productRepository) {
        this.basketRepository = basketRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public Order checkout(Customer customer, PaymentDetails paymentDetails) {
        var basketItems = basketRepository.findAll();
        if (basketItems.isEmpty()) {
            throw new IllegalArgumentException("Basket is empty");
        }

        // Validate payment (simple check)
        if (!isValidPayment(paymentDetails)) {
            throw new IllegalArgumentException("Invalid payment details");
        }

        // Check stock
        for (var item : basketItems) {
            var product = productRepository.findById(item.product().id())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
            if (item.quantity() > product.stock()) {
                throw new IllegalArgumentException("Insufficient stock for product " + product.id());
            }
        }

        // Update stock
        for (var item : basketItems) {
            var product = productRepository.findById(item.product().id()).get();
            var updatedProduct = new Product(product.id(), product.name(), product.description(),
                    product.price(), product.stock() - item.quantity());
            productRepository.save(updatedProduct);
        }

        // Create order items
        var orderItems = basketItems.stream()
                .map(item -> new OrderItem(item.product().id(), item.product().name(),
                        item.quantity(), item.product().price()))
                .collect(Collectors.toList());

        var totalPrice = basketItems.stream()
                .map(BasketItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        var order = new Order(null, customer, orderItems, OrderStatus.PROCESSING, totalPrice);
        var savedOrder = orderRepository.save(order);

        // Clear basket
        basketRepository.clear();

        return savedOrder;
    }

    private boolean isValidPayment(PaymentDetails paymentDetails) {
        // Simple validation: card number starts with 4 (Visa), expiry not past, cvv 3
        // digits
        return paymentDetails.cardNumber().startsWith("4") &&
                !paymentDetails.expiryDate().equals("01/20") &&
                paymentDetails.cvv().length() == 3;
    }
}