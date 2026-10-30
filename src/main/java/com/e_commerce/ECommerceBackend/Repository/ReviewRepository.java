package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    Page<Review> findByProductProductIdAndIsDeleted(UUID productId, Pageable pageable, boolean IsDeleted);
    Optional<Review> findByUserUserIdAndProductProductIdAndIsDeleted(UUID userId, UUID productId, boolean IsDeleted);
}
