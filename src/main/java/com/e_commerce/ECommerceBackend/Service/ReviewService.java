package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.dto.Requests.ReviewRequest;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.dto.response.ReviewResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface ReviewService {
    @Transactional
    ReviewResponse createOrUpdate(UUID userId, UUID productId, ReviewRequest request);

    @Transactional(readOnly = true)
    PageResponse<ReviewResponse> getProductReviews(UUID productId, Pageable pageable);


    @Transactional
    String deleteReview(UUID userId, UUID reviewId);
}
