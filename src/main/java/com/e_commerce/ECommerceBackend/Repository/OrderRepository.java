package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.Order;
import com.e_commerce.ECommerceBackend.Entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    /** Fast path for a replayed request. Not a guarantee — the unique index is. */
    Optional<Order> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);

    Optional<Order> findByCheckoutSessionId(UUID checkoutSessionId);

    Optional<Order> findByIdAndUserId(UUID id, UUID userId);

    Optional<Order> findById(UUID id);

    List<Order> findByUserIdOrderByCreatedAtDesc(UUID userId);

    /** Webhook handling locks the row first so two deliveries cannot interleave. */
    @Query(value = "SELECT id FROM orders WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<UUID> lockRow(@Param("id") UUID id);

    /** Native on purpose: "Order" as a JPQL entity name is needlessly ambiguous. */
    @Query(value = "SELECT * FROM orders WHERE status = :status AND created_at < :cutoff",
           nativeQuery = true)
    List<Order> findStale(@Param("status") String status, @Param("cutoff") Instant cutoff);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}
