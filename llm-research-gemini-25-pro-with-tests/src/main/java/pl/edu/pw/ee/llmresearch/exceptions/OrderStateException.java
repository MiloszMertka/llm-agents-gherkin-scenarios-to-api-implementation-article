package pl.edu.pw.ee.llmresearch.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class OrderStateException extends RuntimeException {
    public OrderStateException(String message) {
        super(message);
    }
}
