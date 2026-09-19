package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class AdminAlreadyExistsException extends ApiException {
    public AdminAlreadyExistsException(String email) {
        super("An account with Email " + email + " already exists", HttpStatus.CONFLICT);
    }
}
