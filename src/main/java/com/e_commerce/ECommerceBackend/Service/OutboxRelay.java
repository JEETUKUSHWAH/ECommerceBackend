package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.OutboxEvent;
import com.e_commerce.ECommerceBackend.Repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Polls the outbox and "publishes". Swap the log line for a KafkaTemplate send,
 * an SNS publish, or drop this class entirely and point Debezium at the table.
 *
 * Delivery is at-least-once, which is why every consumer must dedupe — exactly
 * what processed_events does on the receiving side.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxRelay {

    private final OutboxEventRepository outboxRepository;

    @Scheduled(fixedDelayString = "PT2S")
    @Transactional
    public void publishPending() {
        List<OutboxEvent> batch = outboxRepository.findUnpublished(PageRequest.of(0, 50));
        for (OutboxEvent event : batch) {
            log.info("PUBLISH {} {} -> {}", event.getEventType(), event.getAggregateId(), event.getPayload());
            event.setPublishedAt(Instant.now());
        }
    }
}
