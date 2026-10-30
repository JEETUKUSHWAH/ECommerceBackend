package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    Optional<CartItem> findByCartIdAndProductProductId(UUID cartId, UUID productId);
    List<CartItem> findByUserId(UUID userId);

    List<CartItem> findByUserIdAndIdIn(UUID userId, List<UUID> ids);

    Optional<CartItem> findByUserIdAndProductProductId(UUID userId, UUID productId);

    void deleteByUserIdAndProductProductIdIn(UUID userId, List<UUID> productIds);

}
