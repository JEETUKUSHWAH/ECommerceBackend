package com.e_commerce.ECommerceBackend.dto.response;
import com.e_commerce.ECommerceBackend.Entity.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponseDTO (
    UUID userId,
    String userName,
    String userPassword,
    String userPrimaryEmail,
    String userContactNo,
    LocalDate userDOB,
    String userAltContactNo,
    String userGender,
    String userHouseNo,
    String homeLocality,
    String homeDistrict,
    String homeCity,
    String homeZipCode,
    String homeState,
    String userOfficeBuilding,
    String officeLocality,
    String officeApartment,
    String officeCompanyName,
    String officeDistrict,
    String officeCity,
    String officeZipCode,
    String officeState,
    LocalDateTime lastLogin,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    boolean mobileVerified,
    boolean profileCompleted,
    Integer failedAttempts ,
    LocalDateTime lockedUntil,
    User.UserStatus userStatus,
    String userRole,
    LocalDateTime expiresAt




) {

    public static UserResponseDTO of(UUID userId,String userName, String userPassword, String userPrimaryEmail, String userContactNo, LocalDate userDOB, String userAltContactNo, String userGender,
                                         String userHouseNo, String homeLocality, String homeDistrict, String homeCity, String homeZipCode, String homeState,
                                         String userOfficeBuilding, String officeLocality, String officeApartment, String officeCompanyName, String officeDistrict, String officeCity, String officeZipCode, String officeState,
                                         LocalDateTime lastLogin, LocalDateTime createdAt, LocalDateTime updatedAt, boolean mobileVerified, boolean profileCompleted,  Integer failedAttempts , LocalDateTime lockedUntil, User.UserStatus userStatus, String userRole, LocalDateTime expiresAt
                                        ){
        return new UserResponseDTO(userId, userName, userPassword, userPrimaryEmail, userContactNo, userDOB, userAltContactNo, userGender, userHouseNo, homeLocality, homeDistrict, homeCity, homeZipCode, homeState, userOfficeBuilding, officeLocality, officeApartment, officeCompanyName, officeDistrict, officeCity, officeZipCode, officeState, lastLogin, createdAt, updatedAt, mobileVerified, profileCompleted, failedAttempts , lockedUntil, userStatus, userRole, expiresAt
        );
    }

}
