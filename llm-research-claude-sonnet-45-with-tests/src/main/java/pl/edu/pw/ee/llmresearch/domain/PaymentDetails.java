package pl.edu.pw.ee.llmresearch.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDetails {
    @JsonProperty("cardNumber")
    private String cardNumber;

    @JsonProperty("expiryDate")
    private String expiryDate;

    @JsonProperty("cvv")
    private String cvv;

    public boolean isValid() {
        if (cardNumber == null || expiryDate == null || cvv == null) {
            return false;
        }

        // Validate card number starts with 4 (Visa)
        if (!cardNumber.startsWith("4")) {
            return false;
        }

        // Validate card number length (13-19 digits)
        if (cardNumber.length() < 13 || cardNumber.length() > 19) {
            return false;
        }

        // Validate expiry date format (MM/YY)
        if (!expiryDate.matches("\\d{2}/\\d{2}")) {
            return false;
        }

        // Validate expiry date is not in the past
        final var parts = expiryDate.split("/");
        final var month = Integer.parseInt(parts[0]);
        final var year = Integer.parseInt(parts[1]) + 2000;

        if (month < 1 || month > 12) {
            return false;
        }

        final var now = java.time.LocalDate.now();
        final var currentYear = now.getYear();
        final var currentMonth = now.getMonthValue();

        if (year < currentYear || (year == currentYear && month < currentMonth)) {
            return false;
        }

        // Validate CVV (3 digits)
        return cvv.matches("\\d{3}");
    }
}
