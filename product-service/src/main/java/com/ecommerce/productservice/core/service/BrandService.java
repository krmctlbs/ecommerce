package com.ecommerce.productservice.core.service;

import com.ecommerce.productservice.core.dto.request.BrandRequest;
import com.ecommerce.productservice.core.dto.response.BrandResponse;

import java.util.List;

public interface BrandService {
    BrandResponse createBrand(BrandRequest request);
    List<BrandResponse> getAllBrands();
    BrandResponse getBrandById(Long id);
}
