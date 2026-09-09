package com.ecommerce.productservice.core.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotNull(message = "Category identifier must be provided")
    private Long categoryId;

    private Long brandId;

    private String collectionName;

    @NotBlank(message = "Product name cannot be empty")
    private String productName;

    private String productDescription;

    @NotNull(message = "Pricing value must be specified")
    @Min(value = 0, message = "Product price cannot be negative")
    private Double productPrice;

    @NotNull(message = "Initial inventory stock count must be specified")
    @Min(value = 0, message = "Inventory stock count cannot be negative")
    private Integer productStock;
}
