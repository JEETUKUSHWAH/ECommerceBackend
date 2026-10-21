package com.e_commerce.ECommerceBackend.exception;

public class IllegalOrderTransitionException extends RuntimeException {
    public IllegalOrderTransitionException(String message) {
        super(message);
    }
}
