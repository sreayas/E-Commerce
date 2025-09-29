package com.ey.service;

import java.util.List;

import com.ey.dto.ReviewRequest;
import com.ey.dto.ReviewResponse;

public interface ReviewService {
    ReviewResponse addReview(ReviewRequest request);
    List<ReviewResponse> getReviewsByProductId(Long productId);
    List<ReviewResponse> getReviewsByUserId(Long userId);
}
