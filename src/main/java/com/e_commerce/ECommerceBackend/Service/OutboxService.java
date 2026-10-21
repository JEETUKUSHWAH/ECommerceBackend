package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.OutboxEvent;
import com.e_commerce.ECommerceBackend.Repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

/**
 * Call {@link #record} from INSIDE the business transaction, never after it.
 * If the transaction rolls back, the outbox row rolls back with it — that is
 * what stops a downstream consumer from reacting to an order that was never
 * actually created. Never publish to a broker directly from here; that job
 * belongs to a relay (see OutboxRelay) that polls this table afterward.
 */
@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxEventRepository outboxRepository;
    private final JsonMapper jsonMapper;

    public void record(String aggregateType, String aggregateId, String eventType, Object payload) {
        outboxRepository.save(OutboxEvent.of(aggregateType, aggregateId, eventType, toJson(payload)));
    }

    private String toJson(Object payload) {
        // JsonMapper#writeValueAsString throws the unchecked JacksonException in
        // Jackson 3, not the old checked JsonProcessingException — no try/catch needed.
        String json = jsonMapper.writeValueAsString(payload);
        return json.length() <= 4000 ? json : json.substring(0, 4000);
    }
}
