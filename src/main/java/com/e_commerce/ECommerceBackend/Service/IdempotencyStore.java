package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.IdempotencyRecord;
import com.e_commerce.ECommerceBackend.Repository.IdempotencyRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Every method runs in its own transaction (REQUIRES_NEW) so the ledger survives
 * a rollback of the business transaction. On PostgreSQL a constraint violation
 * poisons the whole transaction, so the insert attempt and the follow-up read
 * MUST NOT share one.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class IdempotencyStore {

    private final IdempotencyRecordRepository repository;

    /** @throws DataIntegrityViolationException when the key already exists. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void insert(UUID userId, String key, String requestHash) {
        repository.saveAndFlush(IdempotencyRecord.start(userId, key, requestHash));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public IdempotencyOutcome inspect(UUID userId, String key, String requestHash, Duration inFlightTimeout) {
        Optional<IdempotencyRecord> found = repository.findByUserIdAndIdemKey(userId, key);
        if (found.isEmpty()) {
            // Lost the insert race then the winner rolled back. Let the caller retry.
            return IdempotencyOutcome.of(IdempotencyOutcome.State.RETRY);
        }

        IdempotencyRecord record = found.get();

        if (!record.getRequestHash().equals(requestHash)) {
            return IdempotencyOutcome.of(IdempotencyOutcome.State.CONFLICT);
        }

        return switch (record.getStatus()) {
            case COMPLETED -> IdempotencyOutcome.completed(record.getResponseBody());
            case FAILED -> takeOver(record);
            case IN_PROGRESS -> record.isStale(Instant.now(), inFlightTimeout)
                    ? takeOver(record)
                    : IdempotencyOutcome.of(IdempotencyOutcome.State.IN_PROGRESS);
        };
    }

    /**
     * Claim an abandoned record. @Version makes this a race that exactly one
     * caller can win; the loser is told the request is still in flight.
     */
    private IdempotencyOutcome takeOver(IdempotencyRecord record) {
        try {
            record.restart();
            repository.saveAndFlush(record);
            return IdempotencyOutcome.of(IdempotencyOutcome.State.RETRY);
        } catch (ObjectOptimisticLockingFailureException e) {
            return IdempotencyOutcome.of(IdempotencyOutcome.State.IN_PROGRESS);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(UUID userId, String key, UUID orderId, String responseBody) {
        repository.findByUserIdAndIdemKey(userId, key).ifPresentOrElse(
                record -> {
                    record.complete(orderId, responseBody);
                    repository.saveAndFlush(record);
                },
                () -> log.warn("Idempotency record {}/{} vanished before completion", userId, key));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(UUID userId, String key, String reason) {
        repository.findByUserIdAndIdemKey(userId, key).ifPresent(record -> {
            record.fail(reason);
            repository.saveAndFlush(record);
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int purgeOlderThan(Instant cutoff) {
        return repository.deleteOlderThan(cutoff);
    }
}

