package com.e_commerce.ECommerceBackend.exception;

import org.springframework.http.HttpStatus;

public class OtpExpiredOrNotFoundException extends ApiException {
    public OtpExpiredOrNotFoundException() {
        super("OTP has expired or was not requested. Please request a new one.", HttpStatus.GONE);
    }
}
