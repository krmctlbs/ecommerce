package com.ecommerce.orderservice.core.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "Product identifier is mandatory")
    private Long productId;

    @NotBlank(message = "Product display name cannot be blank")
    private String productName;

    private String brandName;
    private String collectionName;

    @NotNull(message = "Item unit pricing must be specified")
    @Min(value = 0, message = "Pricing cannot be negative")
    private Double unitPrice;

    @NotNull(message = "Selected item quantity must be specified")
    @Min(value = 1, message = "Item quantity must be at least 1")
    private Integer quantity;

    public Double getLineTotal() {
        if (unitPrice == null || quantity == null) {
            return 0.0;
        }
        return Math.round(unitPrice * quantity * 100.0) / 100.0;
    }
}
