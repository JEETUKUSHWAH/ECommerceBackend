package com.e_commerce.ECommerceBackend.dto.response;

import com.e_commerce.ECommerceBackend.Entity.User;

public record UserTokenResponse(
        String  accessToken,
        String  refreshToken,
        long expiresIn,
        String tokenType,
        User user
        // ISO datetime so frontend knows when session ends
) {

    public static UserTokenResponse of(String accessToken, String refreshToken, long expiresIn, User user) {
        return new UserTokenResponse(accessToken, refreshToken, expiresIn, "Bearer", user);
    }

}


