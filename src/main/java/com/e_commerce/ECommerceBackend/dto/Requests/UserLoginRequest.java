package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotBlank;

public  record UserLoginRequest(
        @NotBlank  String userMobileNo,
        @NotBlank String password        // ← the key new field
) {
}
