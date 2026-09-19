package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class AlreadyCredUpdatingException extends ApiException {
    public AlreadyCredUpdatingException(String cred) {
        super("Another device is updating " + cred+ ", please wait for 10 minutes or stop signing up using another device.", HttpStatus.CONFLICT);
    }
}
