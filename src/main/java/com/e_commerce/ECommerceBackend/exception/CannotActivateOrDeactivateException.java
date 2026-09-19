package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class CannotActivateOrDeactivateException extends ApiException {
    public CannotActivateOrDeactivateException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
