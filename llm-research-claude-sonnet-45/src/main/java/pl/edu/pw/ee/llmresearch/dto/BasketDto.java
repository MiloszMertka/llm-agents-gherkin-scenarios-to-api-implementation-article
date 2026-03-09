package pl.edu.pw.ee.llmresearch.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BasketDto {
    private List<BasketItemDto> items;
    private BigDecimal totalPrice;
}
