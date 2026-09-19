package com.e_commerce.ECommerceBackend.dto.response;

import com.e_commerce.ECommerceBackend.Entity.Admin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record AdminResponseDTO(UUID adminId,
                               String adminName,
                               String adminPassword,
                               String adminPrimaryEmail,
                               String adminContactNo,
                               LocalDate adminDOB,
                               String adminAddress,
                               String adminGender,
                               LocalDateTime lastLogin,
                               LocalDateTime createdAt ,
                               LocalDateTime updatedAt ,
                               boolean mobileVerified,
                               Integer failedAttempts ,
                               LocalDateTime lockedUntil,
                               Admin.AdminStatus adminStatus,
                               String adminRole,
                               LocalDateTime expiresAt)
{
    public AdminResponseDTO responseDTO(UUID adminId, String adminName, String adminPassword, String adminPrimaryEmail, String adminContactNo,
                                        LocalDate adminDOB, String adminAddress, String adminGender, LocalDateTime lastLogin, LocalDateTime createdAt ,
                                        LocalDateTime updatedAt , boolean mobileVerified, Integer failedAttempts , LocalDateTime lockedUntil,
                                        Admin.AdminStatus adminStatus, String adminRole, LocalDateTime expiresAt){
        return new AdminResponseDTO(adminId, adminName, adminPassword,adminPrimaryEmail, adminContactNo, adminDOB, adminAddress, adminGender, lastLogin, createdAt , updatedAt , mobileVerified, failedAttempts , lockedUntil, adminStatus, adminRole, expiresAt);
    }
}
