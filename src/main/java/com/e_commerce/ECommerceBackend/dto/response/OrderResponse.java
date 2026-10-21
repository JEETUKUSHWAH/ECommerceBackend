package com.e_commerce.ECommerceBackend.dto.response;

import com.e_commerce.ECommerceBackend.Entity.Order;
import com.e_commerce.ECommerceBackend.Entity.OrderStatus;
import com.e_commerce.ECommerceBackend.Entity.SourceType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        OrderStatus status,
        SourceType source,
        String currency,
        BigDecimal subtotal,
        BigDecimal tax,
        BigDecimal shipping,
        BigDecimal totalAmount,
        String paymentIntentId,
        String clientSecret,
        Instant createdAt,
        List<OrderItemResponse> items,
        /** true when this response was replayed from the idempotency ledger. */
        boolean replayed
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(), order.getStatus(), order.getSource(), order.getCurrency(),
                order.getSubtotal(), order.getTax(), order.getShipping(), order.getTotalAmount(),
                order.getPaymentIntentId(), null, order.getCreatedAt(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                false);
    }

    public OrderResponse withPayment(String paymentIntentId, String clientSecret) {
        return new OrderResponse(orderId, status, source, currency, subtotal, tax, shipping,
                totalAmount, paymentIntentId, clientSecret, createdAt, items, replayed);
    }

    public OrderResponse asReplay() {
        return new OrderResponse(orderId, status, source, currency, subtotal, tax, shipping,
                totalAmount, paymentIntentId, clientSecret, createdAt, items, true);
    }
}
