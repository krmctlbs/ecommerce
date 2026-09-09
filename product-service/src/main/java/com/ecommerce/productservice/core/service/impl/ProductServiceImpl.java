package com.ecommerce.productservice.core.service.impl;

import com.ecommerce.productservice.core.dto.request.ProductRequest;
import com.ecommerce.productservice.core.dto.response.ProductResponse;
import com.ecommerce.productservice.core.entity.Brand;
import com.ecommerce.productservice.core.entity.Category;
import com.ecommerce.productservice.core.entity.Product;
import com.ecommerce.productservice.core.entity.Review;
import com.ecommerce.productservice.core.exception.OutOfStockException;
import com.ecommerce.productservice.core.exception.ResourceNotFoundException;
import com.ecommerce.productservice.core.repository.BrandRepository;
import com.ecommerce.productservice.core.repository.CategoryRepository;
import com.ecommerce.productservice.core.repository.ProductRepository;
import com.ecommerce.productservice.core.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Cannot create product! Category not found with ID: " + request.getCategoryId()));

        Brand brand = null;
        if (request.getBrandId() != null) {
            brand = brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cannot attach brand! Brand not found with ID: " + request.getBrandId()));
        }

        Product product = new Product();
        product.setCategory(category);
        product.setBrand(brand);
        product.setCollectionName(request.getCollectionName());
        product.setProductName(request.getProductName());
        product.setProductDescription(request.getProductDescription());
        product.setProductPrice(request.getProductPrice());
        product.setProductStock(request.getProductStock());

        Product savedProduct = productRepository.save(product);
        log.info("Successfully registered catalog item: '{}' under product ID: {}. Cache evicted.", savedProduct.getProductName(), savedProduct.getProductId());

        return mapToResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "products")
    public List<ProductResponse> getAllProducts() {
        log.info("Fetching entire catalog inventory from PostgreSQL database (Cache Miss)");
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product inventory item not found with ID: " + id));
        return mapToResponse(product);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot update! Product not found with ID: " + id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));

        Brand brand = null;
        if (request.getBrandId() != null) {
            brand = brandRepository.findById(request.getBrandId())
                    .orElseThrow(() -> new ResourceNotFoundException("Brand not found with ID: " + request.getBrandId()));
        }

        product.setCategory(category);
        product.setBrand(brand);
        product.setCollectionName(request.getCollectionName());
        product.setProductName(request.getProductName());
        product.setProductDescription(request.getProductDescription());
        product.setProductPrice(request.getProductPrice());
        product.setProductStock(request.getProductStock());

        Product updatedProduct = productRepository.save(product);
        log.info("Updated catalog specifications for Product ID: {}. Cache evicted.", updatedProduct.getProductId());

        return mapToResponse(updatedProduct);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cannot delete! Product not found with ID: " + id);
        }
        productRepository.deleteById(id);
        log.info("Permanently removed Product ID: {} from persistent database and cleared catalog cache", id);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse deductStock(Long productId, Integer quantity) {
        Product product = productRepository.findByIdWithLock(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot deduct stock! Product not found with ID: " + productId));

        if (product.getProductStock() < quantity) {
            log.error("Insufficient inventory for Product ID: {}. Requested: {}, Available: {}", productId, quantity, product.getProductStock());
            throw new OutOfStockException("Insufficient stock for product '" + product.getProductName() + "'. Available stock: " + product.getProductStock());
        }

        product.setProductStock(product.getProductStock() - quantity);
        Product savedProduct = productRepository.save(product);
        log.info("Successfully deducted {} units from Product ID: {}. Remaining stock: {}. Cache evicted.", quantity, productId, savedProduct.getProductStock());

        return mapToResponse(savedProduct);
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse restoreStock(Long productId, Integer quantity) {
        Product product = productRepository.findByIdWithLock(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot restore stock! Product not found with ID: " + productId));

        product.setProductStock(product.getProductStock() + quantity);
        Product savedProduct = productRepository.save(product);
        log.info("Successfully restored {} units to Product ID: {}. Updated stock: {}. Cache evicted.", quantity, productId, savedProduct.getProductStock());

        return mapToResponse(savedProduct);
    }

    private ProductResponse mapToResponse(Product product) {
        Long brandId = product.getBrand() != null ? product.getBrand().getBrandId() : null;
        String brandName = product.getBrand() != null ? product.getBrand().getBrandName() : "Unassigned";

        List<Review> reviews = product.getReviews();
        int reviewCount = (reviews != null) ? reviews.size() : 0;
        double averageRating = 0.0;

        if (reviewCount > 0) {
            double totalRating = reviews.stream()
                    .mapToInt(Review::getRating)
                    .sum();

            averageRating = Math.round((totalRating / reviewCount) * 10.0) / 10.0;
        }

        return new ProductResponse(
                product.getProductId(),
                product.getCategory().getCategoryId(),
                product.getCategory().getCategoryName(),
                brandId,
                brandName,
                product.getCollectionName(),
                product.getProductName(),
                product.getProductDescription(),
                product.getProductPrice(),
                product.getProductStock(),
                averageRating,
                reviewCount
        );
    }
}
