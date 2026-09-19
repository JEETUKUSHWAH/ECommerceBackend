package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class InvalidVerificationTokenException extends ApiException {
    public InvalidVerificationTokenException() {
        super("Verification token is invalid or has expired. Please verify your OTP again.", HttpStatus.UNAUTHORIZED);
    }
}
