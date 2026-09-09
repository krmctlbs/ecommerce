package com.ecommerce.productservice.core.controller;

import com.ecommerce.productservice.core.dto.request.BrandRequest;
import com.ecommerce.productservice.core.dto.response.BrandResponse;
import com.ecommerce.productservice.core.service.BrandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BrandResponse createBrand(@RequestBody @Valid BrandRequest request) {
        return brandService.createBrand(request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<BrandResponse> getAllBrands() {
        return brandService.getAllBrands();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public BrandResponse getBrandById(@PathVariable Long id) {
        return brandService.getBrandById(id);
    }
}
