package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class IncreaseOrDecreaseStockException extends AppException {
    public IncreaseOrDecreaseStockException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
