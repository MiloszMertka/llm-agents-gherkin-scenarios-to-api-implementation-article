package pl.edu.pw.ee.llmresearch.domain;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentDetails {
    private String cardNumber;
    private String expiryDate; // MM/YY
    private String cvv;
}
