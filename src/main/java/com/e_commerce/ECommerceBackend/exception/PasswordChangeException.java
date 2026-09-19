package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class PasswordChangeException extends ApiException {
    public PasswordChangeException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
