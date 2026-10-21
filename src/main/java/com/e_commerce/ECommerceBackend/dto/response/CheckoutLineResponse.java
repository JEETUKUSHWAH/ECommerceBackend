package com.e_commerce.ECommerceBackend.dto.response;

import com.e_commerce.ECommerceBackend.Entity.CheckoutLine;

import java.math.BigDecimal;
import java.util.UUID;

public record CheckoutLineResponse(
        UUID productId,
        String sku,
        String name,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {
    public static CheckoutLineResponse from(CheckoutLine line) {
        return new CheckoutLineResponse(
                line.getProductId(), line.getSku(), line.getName(),
                line.getUnitPrice(), line.getQuantity(), line.getLineTotal());
    }
}
