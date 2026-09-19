package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends AppException {
    public UnauthorizedException(String m) {
        super(m, HttpStatus.UNAUTHORIZED);
    }
}
