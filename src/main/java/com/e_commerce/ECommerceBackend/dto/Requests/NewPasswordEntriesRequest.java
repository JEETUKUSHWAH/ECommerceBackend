package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotBlank;

public record NewPasswordEntriesRequest(

        @NotBlank String verificationToken,
        @NotBlank String oldPassword,
        @NotBlank String newPassword,
        @NotBlank String confirmNewPassword

) {}
