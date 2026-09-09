package com.ecommerce.productservice.core.controller;

import com.ecommerce.productservice.core.dto.request.ProductRequest;
import com.ecommerce.productservice.core.dto.response.ProductResponse;
import com.ecommerce.productservice.core.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestBody @Valid ProductRequest productRequest) {
        checkAdminRole(userRole);
        return productService.createProduct(productRequest);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse updateProduct(
            @PathVariable Long id, 
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestBody @Valid ProductRequest productRequest) {
        checkAdminRole(userRole);
        return productService.updateProduct(id, productRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {
        checkAdminRole(userRole);
        productService.deleteProduct(id);
    }

    @PutMapping("/{id}/deduct")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse deductStock(@PathVariable Long id, @RequestParam @Min(value = 1, message = "Quantity must be at least 1") Integer quantity) {
        return productService.deductStock(id, quantity);
    }

    @PutMapping("/{id}/restore")
    @ResponseStatus(HttpStatus.OK)
    public ProductResponse restoreStock(@PathVariable Long id, @RequestParam @Min(value = 1, message = "Quantity must be at least 1") Integer quantity) {
        return productService.restoreStock(id, quantity);
    }

    private void checkAdminRole(String userRole) {
        if (userRole == null || !userRole.equals("ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: Requires ADMIN role.");
        }
    }
}
