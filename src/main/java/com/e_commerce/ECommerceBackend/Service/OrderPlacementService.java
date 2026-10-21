package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.Order;
import com.e_commerce.ECommerceBackend.Repository.OrderRepository;
import com.e_commerce.ECommerceBackend.dto.response.OrderResponse;
import com.e_commerce.ECommerceBackend.dto.Requests.PlaceOrderRequest;
import com.e_commerce.ECommerceBackend.exception.IdempotencyKeyReuseException;
import com.e_commerce.ECommerceBackend.exception.RequestInProgressException;
import com.e_commerce.ECommerceBackend.exception.SessionAlreadyOrderedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Orchestrates several independent transactions. NOT @Transactional itself —
 * it must stay alive after an inner transaction rolls back.
 *
 * Layers of duplicate protection, weakest to strongest:
 *   1. idempotency ledger  -> catches retries before any work is done
 *   2. session row lock    -> serialises concurrent placements on one session
 *   3. session state check -> a consumed session cannot be ordered twice
 *   4. UNIQUE indexes      -> the only guarantee that actually holds under a race
 *
 * Layers 1-3 are optimisations. Layer 4 is the correctness argument.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderPlacementService {

    private final IdempotencyService idempotencyService;
    private final OrderCreator orderCreator;
    private final OrderUpdater orderUpdater;
    private final OrderRepository orderRepository;
    private final PaymentGateway paymentGateway;

    public OrderResponse place(UUID userId, String idempotencyKey, PlaceOrderRequest request) {

        IdempotencyOutcome outcome = idempotencyService.begin(userId, idempotencyKey, request);

        switch (outcome.state()) {
            case COMPLETED -> {
                log.debug("Replaying cached response for key {}", idempotencyKey);
                return idempotencyService.read(outcome.cachedResponse(), OrderResponse.class).asReplay();
            }
            case IN_PROGRESS -> throw new RequestInProgressException(
                    "This order is already being placed. Retry in a moment.");
            case CONFLICT -> throw new IdempotencyKeyReuseException(
                    "Idempotency key was already used with a different request body");
            case NEW, RETRY -> { /* fall through and do the work */ }
        }

        try {
            OrderResponse created = createOrRecoverOrder(userId, idempotencyKey, request);

            // Gateway call is OUTSIDE the transaction: never hold a DB transaction
            // open across a network call to a third party.
            PaymentIntent intent = paymentGateway.createIntent(
                    created.orderId(), created.totalAmount(), created.currency());
            orderUpdater.attachPaymentIntent(created.orderId(), intent.id());

            OrderResponse response = created.withPayment(intent.id(), intent.clientSecret());

            // Only now is the key considered used up. If anything above threw, the
            // record goes FAILED and the same key may be retried safely, because
            // createOrRecoverOrder is itself idempotent.
            idempotencyService.complete(userId, idempotencyKey, response.orderId(), response);
            return response;

        } catch (RuntimeException e) {
            try {
                idempotencyService.fail(userId, idempotencyKey, e.getMessage());
            } catch (RuntimeException failException) {
                log.error(
                        "Failed to mark idempotency record as FAILED for user={} key={}",
                        userId,
                        idempotencyKey,
                        failException
                );
            }

            throw e;
        }
    }

    /**
     * Creates the order, or — if a concurrent request already created it for this
     * key — returns that one instead of failing. This is what makes a retry after
     * a lost response safe even when the idempotency ledger did not catch it.
     */
    private OrderResponse createOrRecoverOrder(UUID userId, String key, PlaceOrderRequest request) {
        try {
            return orderCreator.createNewOrder(userId, key, request);
        } catch (DataIntegrityViolationException violation) {
            Optional<Order> sameKey = orderRepository.findByUserIdAndIdempotencyKey(userId, key);
            if (sameKey.isPresent()) {
                log.info("Lost the create race for key {}; returning order {}", key, sameKey.get().getId());
                return OrderResponse.from(sameKey.get());
            }
            if (orderRepository.findByCheckoutSessionId(request.sessionId()).isPresent()) {
                throw new SessionAlreadyOrderedException(
                        "An order already exists for this checkout session");
            }
            throw violation;   // something else entirely — do not swallow it
        }
    }
}

