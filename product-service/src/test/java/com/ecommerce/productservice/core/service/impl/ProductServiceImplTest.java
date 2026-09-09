package com.ecommerce.productservice.core.service.impl;

import com.ecommerce.productservice.core.dto.response.ProductResponse;
import com.ecommerce.productservice.core.entity.Category;
import com.ecommerce.productservice.core.entity.Product;
import com.ecommerce.productservice.core.entity.Review;
import com.ecommerce.productservice.core.exception.OutOfStockException;
import com.ecommerce.productservice.core.repository.BrandRepository;
import com.ecommerce.productservice.core.repository.CategoryRepository;
import com.ecommerce.productservice.core.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private BrandRepository brandRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product mockProduct;

    @BeforeEach
    void setUp() {
        Category category = new Category();
        category.setCategoryId(1L);
        category.setCategoryName("Sneakers");

        mockProduct = new Product();
        mockProduct.setProductId(100L);
        mockProduct.setProductName("Air Max");
        mockProduct.setProductStock(10);
        mockProduct.setProductPrice(150.0);
        mockProduct.setCategory(category);
    }

    @Test
    @DisplayName("Should successfully deduct stock when inventory is sufficient")
    void deductStock_SufficientStock_Success() {

        when(productRepository.findByIdWithLock(100L)).thenReturn(Optional.of(mockProduct));
        when(productRepository.save(any(Product.class))).thenReturn(mockProduct);

        ProductResponse response = productService.deductStock(100L, 3);

        assertNotNull(response);
        assertEquals(7, mockProduct.getProductStock()); 
        verify(productRepository, times(1)).save(mockProduct);
    }

    @Test
    @DisplayName("Should throw OutOfStockException when attempting to deduct more than available inventory")
    void deductStock_InsufficientStock_ThrowsException() {

        when(productRepository.findByIdWithLock(100L)).thenReturn(Optional.of(mockProduct));

        OutOfStockException exception = assertThrows(OutOfStockException.class, () -> {
            productService.deductStock(100L, 15); 
        });

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        assertEquals(10, mockProduct.getProductStock()); 
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should accurately calculate average star ratings from multiple customer reviews")
    void getProductById_WithReviews_CalculatesAverageRating() {

        Review r1 = new Review(); r1.setRating(5);
        Review r2 = new Review(); r2.setRating(4);
        Review r3 = new Review(); r3.setRating(4);

        mockProduct.setReviews(Arrays.asList(r1, r2, r3));

        when(productRepository.findById(100L)).thenReturn(Optional.of(mockProduct));

        ProductResponse response = productService.getProductById(100L);

        assertEquals(3, response.getReviewCount());
        assertEquals(4.3, response.getAverageRating());
    }
}
