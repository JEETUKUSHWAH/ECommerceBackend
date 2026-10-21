package com.e_commerce.ECommerceBackend.dto.response;


import com.e_commerce.ECommerceBackend.Entity.OrderItem;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID productId,
        String sku,
        String name,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal lineTotal
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
                item.getProductId(), item.getSku(), item.getName(),
                item.getUnitPrice(), item.getQuantity(), item.getLineTotal());
    }
}
