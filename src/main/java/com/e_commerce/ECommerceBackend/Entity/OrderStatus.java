package com.e_commerce.ECommerceBackend.Entity;

import java.util.EnumSet;
import java.util.Set;

public enum OrderStatus {
    PENDING_PAYMENT,
    CONFIRMED,
    PAYMENT_FAILED,
    CANCELLED;

    private static final Set<OrderStatus> TERMINAL =
            EnumSet.of(CONFIRMED, PAYMENT_FAILED, CANCELLED);

    public boolean isTerminal() {
        return TERMINAL.contains(this);
    }
}
