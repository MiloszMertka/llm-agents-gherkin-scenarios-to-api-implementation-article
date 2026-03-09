package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.*;
import pl.edu.pw.ee.llmresearch.exception.BadRequestException;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public Order checkout(CheckoutRequest request) {
        final var items = basketRepository.findAll();
        if (items.isEmpty()) {
            throw new BadRequestException("Basket is empty");
        }

        validatePayment(request.getPayment());

        // Validate stock for all items against products if defined
        for (final var item : items) {
            final var productOpt = productRepository.findById(item.getId());
            if (productOpt.isPresent()) {
                final var product = productOpt.get();
                if (product.getStock() != null && item.getQuantity() > product.getStock()) {
                    throw new BadRequestException("Insufficient stock for product with id " + item.getId());
                }
            }
        }

        // Create order
        final var orderItems = items.stream()
                .map(i -> OrderItem.builder()
                        .id(i.getId())
                        .name(i.getName())
                        .quantity(i.getQuantity())
                        .price(i.getPrice())
                        .build())
                .toList();

        final var order = Order.builder()
                .status(OrderStatus.PROCESSING)
                .customer(request.getShipping())
                .items(orderItems)
                .build();

        final var saved = orderRepository.save(order);

        // Decrease stock in products if present
        for (final var item : items) {
            productRepository.findById(item.getId()).ifPresent(p -> {
                if (p.getStock() != null) {
                    p.setStock(p.getStock() - item.getQuantity());
                    productRepository.save(p);
                }
            });
        }

        // Clear basket after checkout
        basketRepository.clear();

        return saved;
    }

    private void validatePayment(PaymentDetails payment) {
        if (payment == null || !isValidCard(payment.getCardNumber()) || !isValidExpiry(payment.getExpiryDate())
                || !isValidCvv(payment.getCvv())) {
            throw new BadRequestException("Invalid payment details");
        }
    }

    private boolean isValidCard(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 12 || cardNumber.length() > 19)
            return false;
        // Luhn check
        int sum = 0;
        boolean alternate = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            char c = cardNumber.charAt(i);
            if (!Character.isDigit(c))
                return false;
            int n = c - '0';
            if (alternate) {
                n *= 2;
                if (n > 9)
                    n -= 9;
            }
            sum += n;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    private boolean isValidExpiry(String expiry) {
        try {
            final var parts = expiry.split("/");
            if (parts.length != 2)
                return false;
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt(parts[1]);
            if (month < 1 || month > 12)
                return false;
            // Map YY to 20YY for simplicity
            int fullYear = year >= 100 ? year : 2000 + year;
            final var exp = YearMonth.of(fullYear, month);
            return exp.isAfter(YearMonth.now().minusMonths(1));
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isValidCvv(String cvv) {
        if (cvv == null || cvv.length() != 3)
            return false;
        if (!cvv.chars().allMatch(Character::isDigit))
            return false;
        return !cvv.equals("000");
    }
}
