package pl.edu.pw.ee.llmresearch.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum OrderStatus {
    PROCESSING,
    SHIPPED,
    CANCELLED;

    @JsonCreator
    public static OrderStatus fromString(String value) {
        return OrderStatus.valueOf(value.toUpperCase());
    }
}
