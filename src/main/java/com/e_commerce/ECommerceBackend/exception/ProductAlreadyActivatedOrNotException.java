package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class ProductAlreadyActivatedOrNotException extends ApiException {
    public ProductAlreadyActivatedOrNotException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
