package com.ecommerce.productservice.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long productId;
    private Long categoryId;
    private String categoryName;
    private Long brandId;
    private String brandName;
    private String collectionName;
    private String productName;
    private String productDescription;
    private Double productPrice;
    private Integer productStock;
    private Double averageRating;
    private Integer reviewCount;
}
