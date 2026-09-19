package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class AccountLockedException extends AppException {
    public AccountLockedException(String m) {
        super(m, HttpStatus.LOCKED);
    }
}
