package com.ecommerce.productservice.core.service;

import com.ecommerce.productservice.core.dto.request.ProductRequest;
import com.ecommerce.productservice.core.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {
    ProductResponse createProduct(ProductRequest productRequest);
    List<ProductResponse> getAllProducts();
    ProductResponse getProductById(Long id);
    ProductResponse updateProduct(Long id, ProductRequest productRequest);
    void deleteProduct(Long id);
    ProductResponse deductStock(Long productId, Integer quantity);
    ProductResponse restoreStock(Long productId, Integer quantity);
}
