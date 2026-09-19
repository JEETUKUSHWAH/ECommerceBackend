package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.Service.ReviewService;
import com.e_commerce.ECommerceBackend.dto.Requests.ReviewRequest;
import com.e_commerce.ECommerceBackend.dto.response.ApiResponse;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.dto.response.ReviewResponse;
import com.e_commerce.ECommerceBackend.exception.UserNotExistsException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/product/review")
@RequiredArgsConstructor
@Slf4j
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepository userRepository;

    @PostMapping("/post-review/{product_id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<ReviewResponse>> createOrUpdateReview(Authentication authentication, @PathVariable("product_id") UUID productId, @Valid @RequestBody ReviewRequest reviewRequest){
        User user = userRepository.findByUserContactNo(authentication.getName()).orElseThrow(()-> new UserNotExistsException("User not found"));
        ReviewResponse response = reviewService.createOrUpdate(user.getUserId(), productId,reviewRequest);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/get-product-reviews/{product_id}")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getProductReviews(
            @PathVariable("product_id") UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "user"));
        return ResponseEntity.ok(ApiResponse.success(reviewService.getProductReviews(productId,pageable)));
    }

    @DeleteMapping("/delete-product-review/{review_id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public String deleteProductReview(Authentication authentication, @PathVariable("review_id") UUID reviewId){
        User user = userRepository.findByUserContactNo(authentication.getName()).orElseThrow(() -> new UserNotExistsException("User not found"));
        return reviewService.deleteReview(user.getUserId(),reviewId);
    }


}
