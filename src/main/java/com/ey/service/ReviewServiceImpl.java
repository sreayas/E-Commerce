package com.ey.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ey.dto.ReviewRequest;
import com.ey.dto.ReviewResponse;
import com.ey.entity.Product;
import com.ey.entity.Review;
import com.ey.entity.User;
import com.ey.enums.Role;
import com.ey.repository.OrderRepository;
import com.ey.repository.ProductRepository;
import com.ey.repository.ReviewRepository;
import com.ey.repository.UserRepository;
import com.ey.security.AuthUtil;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private OrderRepository orderRepository;

    @Override
    public ReviewResponse addReview(ReviewRequest request) {
    	Long userId = AuthUtil.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getRole().equals(Role.BUYER)) {
            throw new RuntimeException("Only buyers can post reviews");
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        boolean hasOrderedProduct = orderRepository.existsByUserIdAndOrderItems_ProductId(userId, product.getId());

        if (!hasOrderedProduct) {
            throw new RuntimeException("Cannot review a product you have not purchased");
        }

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(request.getRating());
        review.setTitle(request.getTitle());
        review.setBody(request.getBody());

        Review saved = reviewRepository.save(review);

        return toResponse(saved);
    }

    @Override
    public List<ReviewResponse> getReviewsByProductId(Long productId) {
        List<Review> reviews = reviewRepository.findByProductId(productId);
        return reviews.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReviewResponse> getReviewsByUserId(Long userId) {
        List<Review> reviews = reviewRepository.findByUserId(userId);
        return reviews.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ReviewResponse toResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setProductId(review.getProduct().getId());
        response.setUserId(review.getUser().getId());
        response.setRating(review.getRating());
        response.setTitle(review.getTitle());
        response.setBody(review.getBody());
        return response;
    }
}
