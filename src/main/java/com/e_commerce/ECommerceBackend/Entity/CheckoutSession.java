package com.e_commerce.ECommerceBackend.Entity;

import com.e_commerce.ECommerceBackend.exception.SessionNotUsableException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The convergence point. Buy Now and Cart Checkout both produce one of these,
 * and everything downstream only ever reads from here — never from the live
 * catalog. That is what guarantees the customer pays the price they were quoted.
 *
 * The session id doubles as a natural idempotency anchor: {@code orders} has a
 * UNIQUE constraint on checkout_session_id, so one session can yield at most one order.
 */
@Entity
@Table(name = "checkout_sessions")
@Getter
@Setter
@NoArgsConstructor
public class CheckoutSession {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.18");
    private static final BigDecimal FLAT_SHIPPING = new BigDecimal("49.00");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("5000.00");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private SourceType source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private SessionStatus status;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal tax;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal shipping;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal total;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CheckoutLine> lines = new ArrayList<>();

    public static CheckoutSession open(UUID userId, SourceType source, List<CheckoutLine> lines, Duration ttl) {
        CheckoutSession session = new CheckoutSession();
        session.userId = userId;
        session.source = source;
        session.status = SessionStatus.ACTIVE;
        session.currency = "INR";
        session.createdAt = Instant.now();
        session.expiresAt = session.createdAt.plus(ttl);
        lines.forEach(session::addLine);
        session.priceIt();
        return session;
    }

    private void addLine(CheckoutLine line) {
        line.setSession(this);
        this.lines.add(line);
    }

    private void priceIt() {
        this.subtotal = lines.stream()
                .map(CheckoutLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        this.tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        this.shipping = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : FLAT_SHIPPING;
        this.total = subtotal.add(tax).add(shipping).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isExpired(Instant now) {
        return now.isAfter(expiresAt);
    }

    /** Guard + transition in one place, so no caller can forget the check. */
    public void consume(Instant now) {
        if (status == SessionStatus.CONSUMED) {
            throw new SessionNotUsableException("Checkout session has already been used to place an order");
        }
        if (status == SessionStatus.EXPIRED || isExpired(now)) {
            this.status = SessionStatus.EXPIRED;
            throw new SessionNotUsableException("Checkout session has expired; please start checkout again");
        }
        this.status = SessionStatus.CONSUMED;
    }
}
