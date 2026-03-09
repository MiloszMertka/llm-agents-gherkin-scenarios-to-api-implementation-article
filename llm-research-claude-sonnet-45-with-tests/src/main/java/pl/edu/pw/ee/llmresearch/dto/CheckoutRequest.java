package pl.edu.pw.ee.llmresearch.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.edu.pw.ee.llmresearch.domain.PaymentDetails;
import pl.edu.pw.ee.llmresearch.domain.ShippingDetails;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutRequest {
    @JsonProperty("shipping")
    private ShippingDetails shipping;

    @JsonProperty("payment")
    private PaymentDetails payment;
}
