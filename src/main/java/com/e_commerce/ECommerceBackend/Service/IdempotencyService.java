package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.config.AppProperties;
import tools.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyStore store;
    private final AppProperties properties;
    private final JsonMapper jsonMapper;   // Spring Boot 4 auto-configures this

    public IdempotencyOutcome begin(UUID userId, String key, Object request) {
        String hash = hash(request);
        try {
            store.insert(userId, key, hash);
            return IdempotencyOutcome.of(IdempotencyOutcome.State.NEW);
        } catch (DataIntegrityViolationException alreadySeen) {
            return store.inspect(userId, key, hash, properties.idempotency().inFlightTimeout());
        }
    }

    public void complete(UUID userId, String key, UUID orderId, Object response) {
        store.complete(userId, key, orderId, jsonMapper.writeValueAsString(response));
    }

    public void fail(UUID userId, String key, String reason) {
        store.fail(userId, key, reason);
    }

    public <T> T read(String json, Class<T> type) {
        // JacksonException is unchecked now — no try/catch needed here
        return jsonMapper.readValue(json, type);
    }

    private String hash(Object request) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String json = jsonMapper.writeValueAsString(request);
            byte[] out = digest.digest(json.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(out);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}