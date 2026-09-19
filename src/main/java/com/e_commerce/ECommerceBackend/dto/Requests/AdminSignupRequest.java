package com.e_commerce.ECommerceBackend.dto.Requests;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AdminSignupRequest (

        @NotBlank String adminName,

        @NotBlank @Size(min = 8) String adminPassword,

        @NotBlank String adminPrimaryEmail,

        @NotBlank String adminContactNo,

        @NotNull LocalDate adminDOB,

        @NotBlank String adminAddress,

        @NotBlank String adminGender

){
}
