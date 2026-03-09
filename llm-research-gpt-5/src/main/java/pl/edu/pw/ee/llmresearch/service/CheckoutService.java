package pl.edu.pw.ee.llmresearch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.edu.pw.ee.llmresearch.domain.*;
import pl.edu.pw.ee.llmresearch.exception.BusinessException;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutService {
    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;
    private final OrderService orderService;

    public Order checkout(ShippingDetails shipping, PaymentDetails payment) {
        var items = basketRepository.findAll();
        if (items.isEmpty())
            throw new BusinessException("Basket is empty");
        validatePayment(payment);
        // Sprawdź stany magazynowe (jeśli produkt istnieje w repozytorium z odpowiednim
        // stockiem)
        items.forEach(item -> productRepository.findById(item.id()).ifPresent(product -> {
            if (product.stock() != null && product.stock() < item.quantity()) {
                throw new BusinessException("Insufficient stock for product with id %d".formatted(item.id()));
            }
        }));

        // Utwórz pozycje zamówienia
        List<OrderItem> orderItems = items.stream()
                .map(i -> new OrderItem(i.id(), i.name(), i.quantity(), i.price()))
                .toList();
        var order = new Order(null, new Customer(shipping.name(), shipping.address(), shipping.phone()), orderItems,
                OrderStatus.Processing);
        var saved = orderService.save(order);

        // Zmniejsz stany magazynowe dla produktów znanych
        items.forEach(i -> productRepository.findById(i.id())
                .ifPresent(p -> productRepository.decreaseStock(i.id(), i.quantity())));

        // Wyczyść koszyk
        basketRepository.clear();
        return saved;
    }

    private void validatePayment(PaymentDetails payment) {
        if (payment == null)
            throw new BusinessException("Invalid payment details");
        var cn = payment.cardNumber();
        var exp = payment.expiryDate();
        var cvv = payment.cvv();
        var valid = cn != null && cn.length() == 16 && cn.startsWith("4")
                && exp != null && exp.matches("^(0[1-9]|1[0-2])/[0-9]{2}$")
                && cvv != null && cvv.matches("^[0-9]{3}$");
        if (!valid)
            throw new BusinessException("Invalid payment details");
    }
}
