package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.Order;
import pl.edu.pw.ee.llmresearch.domain.OrderItem;
import pl.edu.pw.ee.llmresearch.domain.OrderStatus;
import pl.edu.pw.ee.llmresearch.dto.CheckoutRequestDto;
import pl.edu.pw.ee.llmresearch.dto.OrderConfirmationDto;
import pl.edu.pw.ee.llmresearch.exception.EmptyBasketException;
import pl.edu.pw.ee.llmresearch.exception.InsufficientStockException;
import pl.edu.pw.ee.llmresearch.exception.InvalidPaymentException;
import pl.edu.pw.ee.llmresearch.mapper.CustomerMapper;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Service
@RequiredArgsConstructor
public class CheckoutService {
    private final BasketService basketService;
    private final OrderService orderService;
    private final ProductService productService;
    private final CustomerMapper customerMapper;

    public OrderConfirmationDto checkout(final CheckoutRequestDto request) {
        var basket = basketService.getBasket();

        if (basket.getItems().isEmpty()) {
            throw new EmptyBasketException();
        }

        // Validate stock before payment to catch inventory issues early
        validateStock(basket);
        validatePaymentDetails(request.getPaymentDetails());

        // Update product stock
        basket.getItems().forEach(item -> productService.updateStock(item.getId(), item.getQuantity()));

        // Create order
        var orderItems = basket.getItems().stream()
                .map(item -> OrderItem.builder()
                        .id(item.getId())
                        .name(item.getName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .toList();

        var order = Order.builder()
                .customer(customerMapper.toEntity(request.getShippingDetails()))
                .items(orderItems)
                .status(OrderStatus.PROCESSING)
                .build();

        var savedOrder = orderService.createOrder(order);

        // Clear basket
        basketService.clearBasket();

        return OrderConfirmationDto.builder()
                .orderId(savedOrder.getId())
                .message("Order placed successfully")
                .build();
    }

    private void validatePaymentDetails(final pl.edu.pw.ee.llmresearch.dto.PaymentDetailsDto paymentDetails) {
        // Validate card number format (simple check for length)
        if (paymentDetails.getCardNumber().length() < 13 || paymentDetails.getCardNumber().length() > 19) {
            throw new InvalidPaymentException();
        }

        // Check if card number starts with valid prefix (4 for Visa)
        if (!paymentDetails.getCardNumber().startsWith("4")) {
            throw new InvalidPaymentException();
        }

        // Validate expiry date format and check if not expired
        try {
            var formatter = DateTimeFormatter.ofPattern("MM/yy");
            var expiryDate = YearMonth.parse(paymentDetails.getExpiryDate(), formatter);
            var now = YearMonth.now();

            if (expiryDate.isBefore(now)) {
                throw new InvalidPaymentException();
            }
        } catch (DateTimeParseException e) {
            throw new InvalidPaymentException();
        }

        // Validate CVV (should be 3 digits)
        if (!paymentDetails.getCvv().matches("\\d{3}")) {
            throw new InvalidPaymentException();
        }
    }

    private void validateStock(final pl.edu.pw.ee.llmresearch.domain.Basket basket) {
        basket.getItems().forEach(item -> {
            var product = productService.getProductEntityById(item.getId());
            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product with id " + item.getId());
            }
        });
    }
}
