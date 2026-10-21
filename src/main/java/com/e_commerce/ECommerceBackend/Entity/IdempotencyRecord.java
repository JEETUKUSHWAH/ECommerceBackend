package com.e_commerce.ECommerceBackend.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Caches the whole response, not just the order id, so a client that lost the
 * original HTTP response gets back byte-identical content on retry.
 */
@Entity
@Table(name = "idempotency_records",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_idempotency_user_key",
                        columnNames = {"user_id", "idem_key"}
                )
        })
@Getter
@NoArgsConstructor
public class IdempotencyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "idem_key", nullable = false, updatable = false, length = 128)
    private String idemKey;

    @Column(name = "request_hash", nullable = false, length = 64)
    private String requestHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private IdempotencyStatus status;

    @Column(name = "order_id")
    private UUID orderId;

    @Column(name = "response_body", length = 4000)
    private String responseBody;

    @Column(name = "failure_reason", length = 512)
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    public static IdempotencyRecord start(UUID userId, String idemKey, String requestHash) {
        IdempotencyRecord r = new IdempotencyRecord();
        r.userId = userId;
        r.idemKey = idemKey;
        r.requestHash = requestHash;
        r.status = IdempotencyStatus.IN_PROGRESS;
        r.createdAt = Instant.now();
        r.updatedAt = r.createdAt;
        return r;
    }

    public void complete(UUID orderId, String responseBody) {
        this.status = IdempotencyStatus.COMPLETED;
        this.orderId = orderId;
        this.responseBody = responseBody;
        this.failureReason = null;
        this.updatedAt = Instant.now();
    }

    public void fail(String reason) {
        this.status = IdempotencyStatus.FAILED;
        this.failureReason = reason == null ? null
                : (reason.length() <= 512 ? reason : reason.substring(0, 512));
        this.updatedAt = Instant.now();
    }

    /** Re-arm a FAILED or abandoned record so the same key may be retried. */
    public void restart() {
        this.status = IdempotencyStatus.IN_PROGRESS;
        this.failureReason = null;
        this.updatedAt = Instant.now();
    }

    public boolean isStale(Instant now, java.time.Duration timeout) {
        return status == IdempotencyStatus.IN_PROGRESS && updatedAt.plus(timeout).isBefore(now);
    }
}
