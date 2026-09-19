package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class InsufficientStockException extends ApiException {
    public InsufficientStockException(String message) {
        super(message, HttpStatus.NOT_ACCEPTABLE);
    }
}
