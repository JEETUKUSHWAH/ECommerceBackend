package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class AlreadySigningUpException extends ApiException {
    public AlreadySigningUpException(String cred) {
        super("Another device is signing up  using  " + cred+ ", please wait for 30 minutes or stop signing up using another device.", HttpStatus.CONFLICT);
    }
}
