package pl.edu.pw.ee.llmresearch.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequestDto {
    @NotNull(message = "Shipping details are required")
    @Valid
    private CustomerDto shippingDetails;

    @NotNull(message = "Payment details are required")
    @Valid
    private PaymentDetailsDto paymentDetails;
}
