package com.ecommerce.productservice.core.service.impl;

import com.ecommerce.productservice.core.dto.request.ReviewRequest;
import com.ecommerce.productservice.core.dto.response.ReviewResponse;
import com.ecommerce.productservice.core.entity.Product;
import com.ecommerce.productservice.core.entity.Review;
import com.ecommerce.productservice.core.exception.ResourceNotFoundException;
import com.ecommerce.productservice.core.repository.ProductRepository;
import com.ecommerce.productservice.core.repository.ReviewRepository;
import com.ecommerce.productservice.core.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ReviewResponse addReview(Long productId, ReviewRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot add review! Product not found with ID: " + productId));

        Review review = new Review();
        review.setProduct(product);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setAuthorName(request.getAuthorName());

        Review savedReview = reviewRepository.save(review);
        log.info("Successfully recorded {} star review for Product ID: {}", savedReview.getRating(), productId);

        return mapToResponse(savedReview);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByProductId(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with ID: " + productId);
        }

        return reviewRepository.findByProductProductId(productId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ReviewResponse mapToResponse(Review review) {
        return new ReviewResponse(
                review.getReviewId(),
                review.getProduct().getProductId(),
                review.getRating(),
                review.getComment(),
                review.getAuthorName(),
                review.getCreatedAt()
        );
    }
}
