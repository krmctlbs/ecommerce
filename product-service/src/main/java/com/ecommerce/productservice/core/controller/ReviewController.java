package com.ecommerce.productservice.core.controller;

import com.ecommerce.productservice.core.dto.request.ReviewRequest;
import com.ecommerce.productservice.core.dto.response.ReviewResponse;
import com.ecommerce.productservice.core.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse addReview(@PathVariable Long productId, @RequestBody @Valid ReviewRequest request) {
        return reviewService.addReview(productId, request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ReviewResponse> getReviewsByProductId(@PathVariable Long productId) {
        return reviewService.getReviewsByProductId(productId);
    }
}
