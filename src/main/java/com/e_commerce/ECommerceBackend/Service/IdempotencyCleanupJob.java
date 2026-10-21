package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

/** Keys are not kept forever; without this the unique index grows without bound. */
@Component
@RequiredArgsConstructor
@Slf4j
public class IdempotencyCleanupJob {

    private final IdempotencyStore store;
    private final AppProperties properties;

    @Scheduled(cron = "0 15 3 * * *")
    public void purge() {
        Instant cutoff = Instant.now().minus(properties.idempotency().retention());
        int removed = store.purgeOlderThan(cutoff);
        if (removed > 0) {
            log.info("Purged {} expired idempotency records", removed);
        }
    }
}
