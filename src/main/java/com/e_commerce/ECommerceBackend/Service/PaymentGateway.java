package com.e_commerce.ECommerceBackend.Service;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentGateway {

    /**
     * MUST be idempotent on {@code orderId}. Real gateways expose this directly:
     * Stripe's RequestOptions.setIdempotencyKey, Razorpay's receipt field, etc.
     * Passing the order id means a retried call returns the SAME intent instead of
     * charging the customer twice.
     */
    PaymentIntent createIntent(UUID orderId, BigDecimal amount, String currency);
}
