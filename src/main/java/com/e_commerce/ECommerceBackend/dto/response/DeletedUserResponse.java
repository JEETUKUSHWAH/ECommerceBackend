package com.e_commerce.ECommerceBackend.dto.response;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;


public record DeletedUserResponse (
        UUID userId,
        String userName,
        String userPassword,
        String userPrimaryEmail,
        String userContactNo,
        LocalDate userDOB,
        String userAltContactNo,
        String userGender,
        String userHomeAddress,
        String userOfficeAddress,
        LocalDateTime lastLogin,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public DeletedUserResponse response(UUID userId, String userName, String userPassword, String userPrimaryEmail, String userContactNo, LocalDate userDOB, String userAltContactNo, String userGender, String userHomeAddress, String userOfficeAddress, LocalDateTime lastLogin, LocalDateTime createdAt, LocalDateTime updatedAt){
        return  new DeletedUserResponse(userId,
               userName, userPassword,userPrimaryEmail, userContactNo, userDOB, userAltContactNo, userGender,
                userHomeAddress, userOfficeAddress, lastLogin, createdAt, updatedAt);
    }

}
