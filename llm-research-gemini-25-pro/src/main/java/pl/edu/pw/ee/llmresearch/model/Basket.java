package pl.edu.pw.ee.llmresearch.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Basket {
    private List<BasketItem> items = new ArrayList<>();
}
