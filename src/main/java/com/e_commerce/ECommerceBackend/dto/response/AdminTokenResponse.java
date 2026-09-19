package com.e_commerce.ECommerceBackend.dto.response;

import com.e_commerce.ECommerceBackend.Entity.Admin;

public record AdminTokenResponse (

        String  accessToken,
        String  refreshToken,
        long expiresIn,
        String tokenType,
        Admin admin
        // ISO datetime so frontend knows when session ends

){

    public static AdminTokenResponse of(String accessToken, String refreshToken, long expiresIn, Admin admin) {
        return new AdminTokenResponse(accessToken, refreshToken, expiresIn, "Bearer", admin);
    }

}
