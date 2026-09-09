package com.ecommerce.productservice.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewResponse {
    private Long reviewId;
    private Long productId;
    private Integer rating;
    private String comment;
    private String authorName;
    private LocalDateTime createdAt;
}
