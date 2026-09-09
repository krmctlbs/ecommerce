package com.ecommerce.productservice.core.service.impl;

import com.ecommerce.productservice.core.dto.request.BrandRequest;
import com.ecommerce.productservice.core.dto.response.BrandResponse;
import com.ecommerce.productservice.core.entity.Brand;
import com.ecommerce.productservice.core.exception.ResourceNotFoundException;
import com.ecommerce.productservice.core.repository.BrandRepository;
import com.ecommerce.productservice.core.service.BrandService;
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
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;

    @Override
    @Transactional
    @CacheEvict(value = "brands", allEntries = true)
    public BrandResponse createBrand(BrandRequest request) {
        Brand brand = new Brand();
        brand.setBrandName(request.getBrandName());
        brand.setCountryOfOrigin(request.getCountryOfOrigin());

        Brand savedBrand = brandRepository.save(brand);
        log.info("Registered catalog brand: '{}' with Brand ID: {}", savedBrand.getBrandName(), savedBrand.getBrandId());
        return mapToResponse(savedBrand);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "brands")
    public List<BrandResponse> getAllBrands() {
        return brandRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BrandResponse getBrandById(Long id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand record not found with ID: " + id));
        return mapToResponse(brand);
    }

    private BrandResponse mapToResponse(Brand brand) {
        return new BrandResponse(
                brand.getBrandId(),
                brand.getBrandName(),
                brand.getCountryOfOrigin()
        );
    }
}
