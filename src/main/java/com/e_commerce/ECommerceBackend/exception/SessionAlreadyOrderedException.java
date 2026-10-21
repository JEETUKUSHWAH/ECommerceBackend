package com.e_commerce.ECommerceBackend.exception;

public class SessionAlreadyOrderedException extends RuntimeException {
    public SessionAlreadyOrderedException(String message) {
        super(message);
    }
}
