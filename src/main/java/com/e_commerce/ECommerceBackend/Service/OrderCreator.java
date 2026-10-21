package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.CheckoutSession;
import com.e_commerce.ECommerceBackend.Entity.Order;
import com.e_commerce.ECommerceBackend.Repository.CheckoutSessionRepository;
import com.e_commerce.ECommerceBackend.Repository.OrderRepository;
import com.e_commerce.ECommerceBackend.dto.response.OrderResponse;
import com.e_commerce.ECommerceBackend.dto.Requests.PlaceOrderRequest;
import com.e_commerce.ECommerceBackend.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * A separate bean from OrderPlacementService on purpose.
 *
 * Spring's @Transactional works through a proxy, so a self-invocation
 * (this.createNewOrder(...)) would run with NO transaction at all. Splitting the
 * beans is what makes REQUIRES_NEW actually take effect, and it lets the caller
 * catch a constraint violation AFTER this transaction has already rolled back —
 * which matters because on PostgreSQL you cannot keep querying inside a
 * transaction that has hit a constraint violation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderCreator {

    private final OrderRepository orderRepository;
    private final CheckoutSessionRepository sessionRepository;
    private final InventoryService inventoryService;
    private final OutboxService outboxService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public OrderResponse createNewOrder(UUID userId, String idempotencyKey, PlaceOrderRequest request) {

        // 1. Lock the session row. Two placements on one session now queue up here.
        sessionRepository.lockRow(request.sessionId(), userId)
                .orElseThrow(() -> new NotFoundException("Checkout session not found"));

        CheckoutSession session = sessionRepository.findByIdAndUserId(request.sessionId(), userId)
                .orElseThrow(() -> new NotFoundException("Checkout session not found"));

        // 2. ACTIVE -> CONSUMED. Throws if already used or expired.
        session.consume(Instant.now());

        // 3. Build from the frozen snapshot. Catalog prices are never re-read here.
        Order order = Order.fromSession(session, idempotencyKey);

        // 4. Flush immediately so the unique indexes speak now, not at commit.
        orderRepository.saveAndFlush(order);

        // 5. Hold stock. Rolls back with everything else if anything below fails.
        inventoryService.reserve(order.getId(), order.getItems());

        OrderResponse response = OrderResponse.from(order);

        // 6. Event commits atomically with the order; a relay publishes it after.
        outboxService.record("ORDER", order.getId().toString(), "ORDER_CREATED", response);

        log.info("Created order {} for user {} via {} (key={})",
                order.getId(), userId, order.getSource(), idempotencyKey);

        return response;
    }
}

