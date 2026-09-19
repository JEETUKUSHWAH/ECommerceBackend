package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(

        @NotBlank String userName,
        @NotBlank String userMobileNo,
        @NotBlank @Size(min = 8) String userPassword

) {}
