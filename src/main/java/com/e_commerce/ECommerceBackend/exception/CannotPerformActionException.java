package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class CannotPerformActionException extends ApiException {
    public CannotPerformActionException(UUID orderId, String message) {
        super(message + "with OrderId: " + orderId, HttpStatus.CONFLICT);
    }
}

