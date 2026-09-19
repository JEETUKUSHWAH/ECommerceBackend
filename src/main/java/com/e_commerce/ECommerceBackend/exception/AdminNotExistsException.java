package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class AdminNotExistsException extends ApiException {
    public AdminNotExistsException(String email) {
        super("An account with given email " + email + " doesn't exists", HttpStatus.CONFLICT);
    }
}
