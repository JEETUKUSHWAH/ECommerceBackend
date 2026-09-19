package com.e_commerce.ECommerceBackend.dto.response;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;


public record PasswordChangeResponse(
        UUID userId,
        String phoneNumber,
        long otpExpiresInSeconds,
        /** Only populated when app.otp-sender.dev-mode=true, for easy local testing. */
        String devOtp
) {

    public PasswordChangeResponse response(UUID userId,String phoneNumber, long otpExpiresInSeconds, String devOtp){
        return  new PasswordChangeResponse(userId, phoneNumber,otpExpiresInSeconds,  devOtp);
    }

}
