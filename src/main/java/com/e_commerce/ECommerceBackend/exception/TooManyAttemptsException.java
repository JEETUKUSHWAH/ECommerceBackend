package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class TooManyAttemptsException extends ApiException {
    public TooManyAttemptsException() {
        super("Too many incorrect attempts. Please request a new OTP.", HttpStatus.TOO_MANY_REQUESTS);
    }
}
