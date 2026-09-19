package com.e_commerce.ECommerceBackend.exception;

import java.util.UUID;

public class EmptyCartException extends RuntimeException {
    public EmptyCartException(UUID userId) {
        super("Cart is empty for user: " + userId);
    }
}
