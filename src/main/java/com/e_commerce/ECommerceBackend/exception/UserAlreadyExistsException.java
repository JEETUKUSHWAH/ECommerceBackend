package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class UserAlreadyExistsException extends ApiException {
    public UserAlreadyExistsException(String phoneNumber) {
        super("An account with phone number " + phoneNumber + " already exists", HttpStatus.CONFLICT);
    }
}
