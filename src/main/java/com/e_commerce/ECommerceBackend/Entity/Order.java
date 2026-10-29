package com.e_commerce.ECommerceBackend.Entity;

import com.e_commerce.ECommerceBackend.exception.IllegalOrderTransitionException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Duplicate protection lives on this table, not in Java:
 *
 *   uk_orders_idempotency (user_id, idempotency_key) -> one order per retry key
 *   uk_orders_session     (checkout_session_id)      -> one order per checkout session
 *
 * An application-level "does it already exist?" check cannot be correct on its
 * own: two threads can both read "no" before either writes. The unique index is
 * the only thing that actually arbitrates. The Java-side lookup is just a fast
 * path that avoids paying for a constraint violation in the common case.
 */
@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "idempotency_key", nullable = false, updatable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "checkout_session_id", nullable = false, updatable = false)
    private UUID checkoutSessionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16, updatable = false)
    private SourceType source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private OrderStatus status;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal tax;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal shipping;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "payment_intent_id", length = 128)
    private String paymentIntentId;

    @Column(name = "payment_id", length = 128)
    private String paymentId;

    @Column(name = "failure_reason", length = 512)
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    public static Order fromSession(CheckoutSession session, String idempotencyKey) {
        Order order = new Order();
        order.userId = session.getUserId();
        order.idempotencyKey = idempotencyKey;
        order.checkoutSessionId = session.getId();
        order.source = session.getSource();
        order.status = OrderStatus.PENDING_PAYMENT;
        order.currency = session.getCurrency();
        order.subtotal = session.getSubtotal();
        order.tax = session.getTax();
        order.shipping = session.getShipping();
        order.totalAmount = session.getTotal();
        order.createdAt = Instant.now();
        order.updatedAt = order.createdAt;
        session.getLines().forEach(line -> {
            OrderItem item = OrderItem.from(line);
            item.setOrder(order);
            order.items.add(item);
        });
        return order;
    }

    public boolean updateOrderStatus(OrderStatus orderStatus){
        if (status == orderStatus) {
            return false;
        }

        this.status = orderStatus;
        return  true;
    }

    // ---- state machine -------------------------------------------------
    // Every transition validates its source state. Replaying a confirmation is
    // a silent no-op (returns false) rather than an error, because webhooks are
    // delivered at-least-once and a duplicate must not blow up.

    public boolean confirmPayment(String paymentId) {
        if (status == OrderStatus.CONFIRMED) {
            return false;                       // already applied, idempotent
        }
        requireStatus(OrderStatus.PENDING_PAYMENT, "confirm payment");
        this.status = OrderStatus.CONFIRMED;
        this.paymentId = paymentId;
        touch();
        return true;
    }

    public boolean failPayment(String reason) {
        if (status == OrderStatus.PAYMENT_FAILED) {
            return false;
        }
        requireStatus(OrderStatus.PENDING_PAYMENT, "fail payment");
        this.status = OrderStatus.PAYMENT_FAILED;
        this.failureReason = truncate(reason);
        touch();
        return true;
    }

    public boolean cancel(String reason) {
        if (status == OrderStatus.CANCELLED || status == OrderStatus.DELIVERED || status == OrderStatus.SHIPPED) {
            return false;
        }
        if( status == OrderStatus.CONFIRMED ) {requireStatus(OrderStatus.CONFIRMED, "cancel");}
        if( status == OrderStatus.PENDING_PAYMENT ) {requireStatus(OrderStatus.PENDING_PAYMENT, "cancel");}
        this.status = OrderStatus.CANCELLED;
        this.failureReason = truncate(reason);
        this.cancellationReason = truncate(this.failureReason);
        touch();
        return true;
    }

    public void attachPaymentIntent(String paymentIntentId) {
        this.paymentIntentId = paymentIntentId;
        touch();
    }

    private void requireStatus(OrderStatus expected, String action) {
        if (this.status != expected) {
            throw new IllegalOrderTransitionException(
                    "Cannot %s: order %s is %s, expected %s ".formatted(action, id, status, expected));
        }
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    private static String truncate(String s) {
        if (s == null) return null;
        return s.length() <= 512 ? s : s.substring(0, 512);
    }
}
