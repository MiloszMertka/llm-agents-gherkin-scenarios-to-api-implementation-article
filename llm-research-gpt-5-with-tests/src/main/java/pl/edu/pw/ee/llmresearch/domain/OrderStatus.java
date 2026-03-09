package pl.edu.pw.ee.llmresearch.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum OrderStatus {
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    CANCELLED("Cancelled");

    private final String value;

    OrderStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }

    @JsonCreator
    public static OrderStatus from(String value) {
        for (var s : values()) {
            if (s.value.equalsIgnoreCase(value))
                return s;
        }
        return null;
    }
}
