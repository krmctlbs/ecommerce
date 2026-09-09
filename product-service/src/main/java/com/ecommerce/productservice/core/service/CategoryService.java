package com.ecommerce.productservice.core.service;

import com.ecommerce.productservice.core.dto.request.CategoryRequest;
import com.ecommerce.productservice.core.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse createCategory(CategoryRequest request);
    List<CategoryResponse> getAllCategories();
    CategoryResponse getCategoryById(Long id);
}
