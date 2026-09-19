package com.e_commerce.ECommerceBackend.dto.response;

public record PasswordChangeOtpVerifyResponse(

    String contact,
    String verificationToken,
    long expiresInSeconds

)
{
    public PasswordChangeOtpVerifyResponse response(String contact, String verificationToken, long expiresInSeconds){
        return new PasswordChangeOtpVerifyResponse(contact, verificationToken, expiresInSeconds);
    }

}
