package pl.edu.pw.ee.llmresearch.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDetails {
    private String cardNumber;
    private String expiryDate;
    private String cvv;
}
