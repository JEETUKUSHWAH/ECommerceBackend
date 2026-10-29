package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.*;
import com.e_commerce.ECommerceBackend.Repository.CartItemRepository;
import com.e_commerce.ECommerceBackend.Repository.CheckoutSessionRepository;
import com.e_commerce.ECommerceBackend.Repository.InventoryRepository;
import com.e_commerce.ECommerceBackend.Repository.ProductRepository;
import com.e_commerce.ECommerceBackend.config.AppProperties;
import com.e_commerce.ECommerceBackend.exception.NotFoundException;
import com.e_commerce.ECommerceBackend.exception.OutOfStockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The only place where the two entry points differ.
 *
 *   BUY_NOW  -> a single transient line, cart untouched
 *   CART     -> the selected cart rows, snapshotted
 *
 * After this, one pipeline.
 */
@Service
@RequiredArgsConstructor
public class CheckoutSessionService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final CheckoutSessionRepository sessionRepository;
    private final AppProperties properties;

    @Transactional
    public CheckoutSession buyNow(UUID userId, UUID productId, int quantity) {
        Product product = productRepository.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new NotFoundException("Product " + productId + " not found"));

        assertSellable(product, quantity);

        return sessionRepository.save(CheckoutSession.open(
                userId,
                SourceType.BUY_NOW,
                List.of(CheckoutLine.of(product, quantity)),
                properties.checkout().sessionTtl()));
    }

    @Transactional
    public CheckoutSession fromCart(UUID userId, List<UUID> cartItemIds) {
        List<CartItem> cartItems = cartItemRepository.findByUserIdAndIdIn(userId, cartItemIds);
        if (cartItems.isEmpty()) {
            throw new NotFoundException("No matching cart items for this user");
        }

        Map<UUID, Product> products = productRepository
                .findByProductIdInAndIsActiveTrue(
                        cartItems.stream()
                                .map(CartItem::getProduct)
                                .map(Product::getProductId)
                                .distinct()
                                .toList()
                )
                .stream()
                .collect(Collectors.toMap(
                        Product::getProductId,
                        Function.identity()
                ));

        List<CheckoutLine> lines = cartItems.stream().map(item -> {
            Product product = products.get(
                    item.getProduct().getProductId()
            );
            if (product == null) {
                throw new NotFoundException("Product " + item.getProduct() + " is no longer available");
            }
            assertSellable(product, item.getQuantity());
            return CheckoutLine.of(product, item.getQuantity());
        }).toList();

        return sessionRepository.save(CheckoutSession.open(
                userId, SourceType.CART, lines, properties.checkout().sessionTtl()));
    }

    /**
     * A courtesy pre-check only. It is NOT the guarantee — stock can vanish between
     * here and order creation. The atomic conditional UPDATE in InventoryService is
     * what actually prevents overselling.
     */
    private void assertSellable(Product product, int quantity) {
        Inventory inventory = inventoryRepository.findById(product.getProductId())
                .orElseThrow(() -> new NotFoundException("No inventory record for " + product.getSku()));
        if (inventory.sellable() < quantity) {
            throw new OutOfStockException(
                    "Only %d left of %s".formatted(inventory.sellable(), product.getSku()));
        }
    }
}
