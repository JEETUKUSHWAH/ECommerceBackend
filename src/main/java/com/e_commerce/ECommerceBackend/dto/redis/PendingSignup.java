package com.e_commerce.ECommerceBackend.dto.redis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a signup that has submitted phone + password but has not yet
 * verified the OTP. Stored in Redis under key: "pending_signup:{phoneNumber}"
 * with a TTL so it auto-expires if the user never verifies.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingSignup implements Serializable {
    private String userName;
    private String phoneNumber;
    private String passwordHash;
    private String otpHash;
    private int attemptsMade;
    private LocalDateTime otpGeneratedAt;
    private LocalDateTime lastResendAt;
}
