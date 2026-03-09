package pl.edu.pw.ee.llmresearch.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Product(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock) {
}
