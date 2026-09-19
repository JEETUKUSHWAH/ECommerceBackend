package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class ResendCooldownException extends ApiException {
    public ResendCooldownException(long secondsRemaining) {
        super("Please wait " + secondsRemaining + " more second(s) before requesting another OTP", HttpStatus.TOO_MANY_REQUESTS);
    }
}
