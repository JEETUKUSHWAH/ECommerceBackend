package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotBlank;

public record ResendOtpRequest(

        @NotBlank String mobileNo

) {
}
