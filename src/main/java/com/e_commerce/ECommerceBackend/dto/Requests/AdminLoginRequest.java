package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotBlank;

public record AdminLoginRequest(

        @NotBlank String adminEmail,
        @NotBlank String password

) {
}
