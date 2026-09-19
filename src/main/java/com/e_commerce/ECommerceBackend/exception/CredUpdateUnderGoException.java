package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class CredUpdateUnderGoException extends ApiException {
    public CredUpdateUnderGoException(String cred) {
        super("Another device is modifying this details using  " + cred+ ", please wait for 30 minutes or stop modifying using another device.", HttpStatus.CONFLICT);
    }
}
