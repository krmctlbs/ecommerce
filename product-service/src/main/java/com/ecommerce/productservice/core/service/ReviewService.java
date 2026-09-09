package com.ecommerce.productservice.core.service;

import com.ecommerce.productservice.core.dto.request.ReviewRequest;
import com.ecommerce.productservice.core.dto.response.ReviewResponse;

import java.util.List;

public interface ReviewService {
    ReviewResponse addReview(Long productId, ReviewRequest request);
    List<ReviewResponse> getReviewsByProductId(Long productId);
}
