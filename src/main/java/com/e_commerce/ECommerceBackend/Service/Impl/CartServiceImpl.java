package com.e_commerce.ECommerceBackend.Service.Impl;

import com.e_commerce.ECommerceBackend.Entity.*;
import com.e_commerce.ECommerceBackend.Repository.CartItemRepository;
import com.e_commerce.ECommerceBackend.Repository.CartRepository;
import com.e_commerce.ECommerceBackend.Repository.ProductRepository;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.Service.CartService;
import com.e_commerce.ECommerceBackend.dto.Requests.CartItemRequest;
import com.e_commerce.ECommerceBackend.dto.response.CartItemResponse;
import com.e_commerce.ECommerceBackend.dto.response.CartResponse;
import com.e_commerce.ECommerceBackend.exception.BadRequestException;
import com.e_commerce.ECommerceBackend.exception.InsufficientStockException;
import com.e_commerce.ECommerceBackend.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartItemRepository  cartItemRepository;


    @Transactional(readOnly = true)
    @Override
    public CartResponse getCart(UUID userId) {
        Cart cart = getOrCreateCart(userId);
        return toResponse(cart);
    }

    @Transactional
    @Override
    public CartResponse addItem(UUID userId, CartItemRequest request) {
        Cart cart = getOrCreateCart(userId);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        if (!product.isActive()) {
            throw new BadRequestException("This product is currently unavailable");
        }

        CartItem existingItem = cartItemRepository.findByCartIdAndProductProductId(cart.getId(), product.getProductId()).orElse(null);
        int desiredQuantity = (existingItem != null ? existingItem.getQuantity() : 0) + request.getQuantity();

        if (product.getStockQuantity() < desiredQuantity) {
            throw new InsufficientStockException("Only " + product.getStockQuantity() + " unit(s) of '" + product.getName() + "' are in stock");
        }

        if (existingItem != null) {
            existingItem.setQuantity(desiredQuantity);
            existingItem.setUserId(userId);
            cartItemRepository.save(existingItem);
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.getQuantity())
                    .userId(userId)
                    .build();
            cart.getItems().add(item);
            cartItemRepository.save(item);
        }

        return toResponse(cartRepository.findById(cart.getId()).orElseThrow());
    }

    @Transactional
    @Override
    public CartResponse updateItem(UUID userId, UUID itemId, CartItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        Product product = item.getProduct();
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new InsufficientStockException("Only " + product.getStockQuantity() + " unit(s) of '" + product.getName() + "' are in stock");
        }

        item.setQuantity(request.getQuantity());
        item.setUpdatedAt(LocalDateTime.now());
        cartItemRepository.save(item);

        return toResponse(cartRepository.findById(cart.getId()).orElseThrow());
    }

    @Transactional
    @Override
    public CartResponse removeItem(UUID userId, UUID itemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        cart.getItems().remove(item);
        cartItemRepository.delete(item);

        return toResponse(cartRepository.findById(cart.getId()).orElseThrow());
    }

    @Transactional
    @Override
    public CartResponse clearCart(UUID userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
        return toResponse(cart);
    }

    private Cart getOrCreateCart(UUID userId) {
        return cartRepository.findByUserUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
            Cart newCart = Cart.builder().user(user).build();
            return cartRepository.save(newCart);
        });
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(item -> {
                    Product product = item.getProduct();
                    BigDecimal lineTotal = product.getEffectivePrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return CartItemResponse.builder()
                            .id(item.getId())
                            .productId(product.getProductId())
                            .productName(product.getName())
                            .productImageUrl(product.getImages().isEmpty() ? null : product.getImages().get(0).getImageUrl())
                            .unitPrice(product.getEffectivePrice())
                            .quantity(item.getQuantity())
                            .lineTotal(lineTotal)
                            .inStock(product.getStockQuantity() >= item.getQuantity())
                            .build();
                })
                .collect(Collectors.toList());

        BigDecimal subtotal = items.stream().map(CartItemResponse::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalItems = items.stream().mapToInt(CartItemResponse::getQuantity).sum();

        return CartResponse.builder()
                .id(cart.getId())
                .items(items)
                .subtotal(subtotal)
                .totalItems(totalItems)
                .build();
    }

    /**
     * Called only after payment is confirmed, and only for CART orders.
     * A Buy Now order must never touch the saved cart — that is the behaviour
     * users expect from Amazon and Flipkart.
     */
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    @Override
    public void clearOrderedItems(Order order) {
        if (order.getSource() != SourceType.CART) {
            return;
        }
        List<UUID> productIds = order.getItems().stream().map(OrderItem::getProductId).toList();
        cartItemRepository.deleteByUserIdAndProductProductIdIn(order.getUserId(), productIds);
    }

}
