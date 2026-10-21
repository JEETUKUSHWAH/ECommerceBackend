package com.e_commerce.ECommerceBackend.Service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stand-in for Stripe/Razorpay/PayU. The important behaviour to copy is the
 * computeIfAbsent: the same order id always yields the same intent.
 */
@Component
@Slf4j
public class FakePaymentGateway implements PaymentGateway {

    private final Map<UUID, PaymentIntent> intents = new ConcurrentHashMap<>();

    @Override
    public PaymentIntent createIntent(UUID orderId, BigDecimal amount, String currency) {
        return intents.computeIfAbsent(orderId, id -> {
            log.info("Creating payment intent for order {} amount {} {}", id, amount, currency);
            String intentId = "pi_" + id.toString().replace("-", "").substring(0, 20);
            return new PaymentIntent(intentId, intentId + "_secret", amount, currency);
        });
    }
}
