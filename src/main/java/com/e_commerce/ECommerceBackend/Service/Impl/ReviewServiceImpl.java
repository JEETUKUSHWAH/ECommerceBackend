package com.e_commerce.ECommerceBackend.Service.Impl;

import com.e_commerce.ECommerceBackend.Entity.Product;
import com.e_commerce.ECommerceBackend.Entity.Review;
import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Repository.ProductRepository;
import com.e_commerce.ECommerceBackend.Repository.ReviewRepository;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.Service.ReviewService;
import com.e_commerce.ECommerceBackend.dto.Requests.ReviewRequest;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.dto.response.ReviewResponse;
import com.e_commerce.ECommerceBackend.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewServiceImpl implements ReviewService {


    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;


    @Transactional
    @Override
    public ReviewResponse createOrUpdate(UUID userId, UUID productId, ReviewRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        Review review = reviewRepository.findByUserUserIdAndProductProductIdAndIsDeleted(userId, productId, false)
                .orElse(Review.builder().user(user).product(product).build());

        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCreatedOrUpdatedAt(LocalDateTime.now());
        review = reviewRepository.save(review);

        recalculateProductRating(product);

        return toResponse(review);
    }

    @Transactional(readOnly = true)
    @Override
    public PageResponse<ReviewResponse> getProductReviews(UUID productId, Pageable pageable) {
        Page<Review> page = reviewRepository.findByProductProductIdAndIsDeleted(productId, pageable, false);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional
    @Override
    public String deleteReview(UUID userId, UUID reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

        if (!review.getUser().getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Review not found with id: " + reviewId);
        }

        Product product = review.getProduct();
        reviewRepository.delete(review);
        recalculateProductRating(product);
        return "Review deleted successfully.";
    }

    private void recalculateProductRating(Product product) {
        var reviews = reviewRepository.findByProductProductIdAndIsDeleted(product.getProductId(), Pageable.unpaged(), false).getContent();
        if (reviews.isEmpty()) {
            product.updateAverageRating(BigDecimal.ZERO);
            product.updateReviewCount(0);
        } else {
            double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
            product.updateAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
            product.updateReviewCount(reviews.size());
        }
        productRepository.save(product);
    }

    private ReviewResponse toResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getReviewId())
                .userFullName(review.getUser().getUserName())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdOrUpdatedAt(review.getCreatedOrUpdatedAt())
                .build();
    }

}
