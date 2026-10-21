package com.e_commerce.ECommerceBackend.exception;

public class SessionNotUsableException extends RuntimeException {
    public SessionNotUsableException(String message) {
        super(message);
    }
}
