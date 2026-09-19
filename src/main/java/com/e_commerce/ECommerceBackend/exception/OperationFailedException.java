package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class OperationFailedException extends ApiException {
    public OperationFailedException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
