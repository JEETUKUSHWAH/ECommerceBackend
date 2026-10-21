package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/** Shape of a gateway callback. Real gateways also sign the raw body — verify that first. */
public record PaymentWebhookRequest(
        @NotBlank String eventId,
        @NotBlank String type,          // payment.succeeded | payment.failed
        @NotNull UUID orderId,
        String paymentId,
        String failureReason
) {}
