package com.e_commerce.ECommerceBackend.dto.response;


import com.e_commerce.ECommerceBackend.Entity.CheckoutSession;
import com.e_commerce.ECommerceBackend.Entity.SourceType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CheckoutSessionResponse(
        UUID sessionId,
        SourceType source,
        String currency,
        BigDecimal subtotal,
        BigDecimal tax,
        BigDecimal shipping,
        BigDecimal total,
        Instant expiresAt,
        List<CheckoutLineResponse> lines
) {
    public static CheckoutSessionResponse from(CheckoutSession s) {
        return new CheckoutSessionResponse(
                s.getId(), s.getSource(), s.getCurrency(),
                s.getSubtotal(), s.getTax(), s.getShipping(), s.getTotal(),
                s.getExpiresAt(),
                s.getLines().stream().map(CheckoutLineResponse::from).toList());
    }
}
