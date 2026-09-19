package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class UserAlreadyExistsExceptionWithEmail extends ApiException {
    public UserAlreadyExistsExceptionWithEmail(String email) {
        super("An account with Email " + email + " already exists", HttpStatus.CONFLICT);
    }
}
