package com.ecommerce.productservice.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrandResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long brandId;
    private String brandName;
    private String countryOfOrigin;
}
