package com.e_commerce.ECommerceBackend.dto.redis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

/**
 * Represents a signup whose OTP has been verified but whose profile has not
 * yet been completed. Stored in Redis under key: "verified_signup:{verificationToken}"
 * with a short TTL - the client must call /complete-profile within this window.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifiedPasswordChange implements Serializable {
    private UUID userId;
    private String phoneNumber;
}
