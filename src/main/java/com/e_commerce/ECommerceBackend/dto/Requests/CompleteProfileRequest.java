package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CompleteProfileRequest(

        @NotBlank String verificationToken,
        @NotBlank String email,
        @NotNull LocalDate dob,
        @NotBlank String altContactNo,
        @NotBlank String gender,
        @NotBlank String userHouseNo,
        @NotBlank String homeLocality,
        @NotBlank String homeDistrict,
        @NotBlank String homeCity,
        @NotBlank String homeZipCode,
        @NotBlank String homeState,
                 String userOfficeBuilding,
                 String officeLocality,
                 String officeApartment,
                 String officeCompanyName,
                 String officeDistrict,
                 String officeCity,
                 String officeZipCode,
                 String officeState

) {
}
