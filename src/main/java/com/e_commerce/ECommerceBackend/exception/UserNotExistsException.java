package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class UserNotExistsException extends ApiException {
    public UserNotExistsException(String phoneNumber) {
        super("An account with phone number " + phoneNumber + " doesn't exists", HttpStatus.CONFLICT);
    }
}
