package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.dto.CheckoutRequest;
import pl.edu.pw.ee.llmresearch.dto.OrderResponse;
import pl.edu.pw.ee.llmresearch.model.Order;
import pl.edu.pw.ee.llmresearch.model.OrderStatus;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderResponse checkout(CheckoutRequest checkoutRequest) {
        var basket = basketRepository.findBasket().orElseThrow(() -> new IllegalStateException("Basket is empty"));

        if (basket.getItems().isEmpty()) {
            throw new IllegalStateException("Basket is empty");
        }

        for (var item : basket.getItems()) {
            var product = productRepository.findById(item.getId())
                    .orElseThrow(() -> new IllegalStateException("Product not found"));
            if (product.getStock() < item.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for product: " + product.getName());
            }
        }

        if (!isValidPayment(checkoutRequest.paymentDetails())) {
            throw new IllegalArgumentException("Invalid payment details");
        }

        var order = new Order();
        order.setCustomer(checkoutRequest.customer());
        order.setItems(basket.getItems());
        order.setStatus(OrderStatus.PROCESSING);
        var savedOrder = orderRepository.save(order);

        for (var item : basket.getItems()) {
            var product = productRepository.findById(item.getId()).orElseThrow();
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }

        basketRepository.clear();

        return new OrderResponse(savedOrder.getId(), savedOrder.getStatus(), "Order placed successfully");
    }

    private boolean isValidPayment(pl.edu.pw.ee.llmresearch.model.PaymentDetails paymentDetails) {
        return paymentDetails.getCardNumber() != null && paymentDetails.getCardNumber().equals("4111111111111111") &&
                paymentDetails.getExpiryDate() != null && !paymentDetails.getExpiryDate().isBlank() &&
                paymentDetails.getCvv() != null && !paymentDetails.getCvv().isBlank();
    }
}
