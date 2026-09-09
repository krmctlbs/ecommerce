package com.ecommerce.orderservice.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userId;
    private List<CartItem> items = new ArrayList<>();
    private Double totalCartPrice = 0.0;

    public Cart(String userId) {
        this.userId = userId;
        this.items = new ArrayList<>();
        this.totalCartPrice = 0.0;
    }

    public void recalculateTotal() {
        if (items == null || items.isEmpty()) {
            this.totalCartPrice = 0.0;
        } else {
            double total = items.stream()
                    .mapToDouble(CartItem::getLineTotal)
                    .sum();
            this.totalCartPrice = Math.round(total * 100.0) / 100.0;
        }
    }
}
