package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.Order;
import com.e_commerce.ECommerceBackend.dto.Requests.CartItemRequest;
import com.e_commerce.ECommerceBackend.dto.response.CartResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface CartService {
    @Transactional(readOnly = true)
    CartResponse getCart(UUID userId);

    @Transactional
    CartResponse addItem(UUID userId, CartItemRequest request);

    @Transactional
    CartResponse updateItem(UUID userId, UUID itemId, CartItemRequest request);

    @Transactional
    CartResponse removeItem(UUID userId, UUID itemId);

    @Transactional
    CartResponse clearCart(UUID userId);

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    void clearOrderedItems(Order order);
}
