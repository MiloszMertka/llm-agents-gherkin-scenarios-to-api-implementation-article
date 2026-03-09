package pl.edu.pw.ee.llmresearch.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Basket {
    private List<BasketItem> items = new ArrayList<>();

    public void addItem(BasketItem item) {
        items.add(item);
    }

    public void removeItem(Long productId) {
        items.removeIf(item -> item.getProductId().equals(productId));
    }

    public void clear() {
        items.clear();
    }
}
