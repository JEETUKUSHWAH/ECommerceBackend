package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class UserExistsException extends ApiException {
    public UserExistsException(String cred) {
        super("An account with " + cred + " already exists, please choose another one.", HttpStatus.CONFLICT);
    }
}
