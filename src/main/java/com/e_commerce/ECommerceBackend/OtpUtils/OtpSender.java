package com.e_commerce.ECommerceBackend.OtpUtils;

public interface OtpSender {
    /**
     * Sends the OTP to the given phone number. Implementations should integrate
     * with a real SMS provider (Twilio, MSG91, AWS SNS, etc.) in production.
     */
    void send(String phoneNumber, String otp);
}
