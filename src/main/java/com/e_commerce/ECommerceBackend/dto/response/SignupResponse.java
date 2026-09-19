package com.e_commerce.ECommerceBackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignupResponse {
    private  String userName;
    private String phoneNumber;
    private long otpExpiresInSeconds;
    /** Only populated when app.otp-sender.dev-mode=true, for easy local testing. */
    private String devOtp;
}
