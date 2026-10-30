package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.CheckoutSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CheckoutSessionRepository extends JpaRepository<CheckoutSession, UUID> {

    Optional<CheckoutSession> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Row lock on the session while an order is being created from it. Concurrent
     * placements serialise here instead of racing all the way to the unique index.
     * Native and id-only on purpose: SELECT ... FOR UPDATE does not mix well with
     * an eagerly fetched collection.
     */
    @Query(value = "SELECT id FROM checkout_sessions WHERE id = :id AND user_id = :userId FOR UPDATE",
           nativeQuery = true)
    Optional<UUID> lockRow(@Param("id") UUID id, @Param("userId") UUID userId);
}
