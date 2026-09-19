package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotBlank;

public record OtpVerifyRequest(

        @NotBlank String phoneNumber,
        @NotBlank String otp
) {


}
