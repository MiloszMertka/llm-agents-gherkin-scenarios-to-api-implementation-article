package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.dto.CheckoutRequest;
import pl.edu.pw.ee.llmresearch.dto.OrderResponse;
import pl.edu.pw.ee.llmresearch.exceptions.EmptyBasketException;
import pl.edu.pw.ee.llmresearch.exceptions.InsufficientStockException;
import pl.edu.pw.ee.llmresearch.exceptions.InvalidPaymentDetailsException;
import pl.edu.pw.ee.llmresearch.exceptions.ProductNotFoundException;
import pl.edu.pw.ee.llmresearch.model.Order;
import pl.edu.pw.ee.llmresearch.model.OrderItem;
import pl.edu.pw.ee.llmresearch.model.OrderStatus;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.dto.CheckoutRequest;
import pl.edu.pw.ee.llmresearch.exceptions.EmptyBasketException;
import pl.edu.pw.ee.llmresearch.exceptions.InvalidPaymentException;
import pl.edu.pw.ee.llmresearch.model.*;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public Order checkout(CheckoutRequest checkoutRequest) {
        Basket basket = basketRepository.getBasket();
        if (basket.getItems().isEmpty()) {
            throw new EmptyBasketException("Basket is empty");
        }

        if (checkoutRequest.paymentDetails() == null || !"valid-token".equals(checkoutRequest.paymentDetails().get("token"))) {
            throw new InvalidPaymentException("Invalid payment details");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        for (BasketItem basketItem : basket.getItems()) {
            Product product = productRepository.findById(basketItem.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
            if (product.getQuantityAvailable() < basketItem.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product " + product.getName());
            }
            product.setQuantityAvailable(product.getQuantityAvailable() - basketItem.getQuantity());
            productRepository.save(product);
            orderItems.add(new OrderItem(product.getId(), basketItem.getQuantity(), product.getPrice()));
        }

        BigDecimal totalPrice = orderItems.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order();
        order.setItems(orderItems);
        order.setTotalPrice(totalPrice);
        order.setStatus(OrderStatus.PROCESSING);
        order.setCustomer(checkoutRequest.shippingDetails());

        orderRepository.save(order);
        basketRepository.clear();

        return order;
    }
}


    private void validatePaymentDetails(pl.edu.pw.ee.llmresearch.dto.PaymentDetails paymentDetails) {
        if (paymentDetails.cardNumber() == null || paymentDetails.cardNumber().length() != 16 || !paymentDetails.cardNumber().startsWith("4")) {
            throw new InvalidPaymentDetailsException("Invalid card number");
        }
        if (paymentDetails.expiryDate() == null || !paymentDetails.expiryDate().matches("(0[1-9]|1[0-2])\\/([0-9]{2})")) {
            throw new InvalidPaymentDetailsException("Invalid expiry date");
        }
        if (paymentDetails.cvv() == null || paymentDetails.cvv().length() != 3) {
            throw new InvalidPaymentDetailsException("Invalid CVV");
        }
    }

    private OrderResponse toOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomer(),
                order.getItems(),
                order.getStatus()
        );
    }
}
