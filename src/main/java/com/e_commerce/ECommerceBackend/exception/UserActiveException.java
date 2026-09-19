package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class UserActiveException extends ApiException {
    public UserActiveException(String phoneNumber) {
        super("An account with phone number " + phoneNumber + " already active", HttpStatus.CONFLICT);
    }}
