package com.e_commerce.ECommerceBackend.Entity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Entity
@Getter
@Setter
@Table(name="admin_details")
@NoArgsConstructor
@AllArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID adminId;

    @Column(name = "admin_name", nullable = false)
    private String adminName;

    @Column(name = "admin_password")
    private String adminPassword;

    @Column(name = "admin_email", unique = true)
    private String adminPrimaryEmail;

    @Column(name = "admin_contact_no")
    private String adminContactNo;

    @Column(name = "admin_dob")
    private LocalDate adminDOB;

    @Column(name ="admin_address")
    private String adminAddress;

    @Column(name = "admin_gender")
    private String adminGender;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column(name = "mobile_verified")
    private boolean mobileVerified;

    @Column(name = "failed_attempts")
    @Builder.Default
    private Integer failedAttempts = 0;
    
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "admin_status", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Admin.AdminStatus adminStatus = AdminStatus.ACTIVE;

    @Column(name = "admin_role")
    private String adminRole ="ROLE_ADMIN";

    @Version
    private Long version ;

    @UpdateTimestamp
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    public boolean isAdminLocked() {
        return lockedUntil != null && lockedUntil.isAfter(LocalDateTime.now());
    }

    @PrePersist
    protected void onCreate(){
        LocalDateTime now = LocalDateTime.now();
        if(createdAt == null)  createdAt  = now;
        updatedAt =  now;
    }

    @PreUpdate
    protected void onUpdate(){
        updatedAt = LocalDateTime.now();
    }

    public boolean isBlockOrDelete(){
        return adminStatus == Admin.AdminStatus.BLOCKED || adminStatus == Admin.AdminStatus.DELETED;
    }

    public enum AdminStatus {
        ACTIVE,
        BLOCKED,
        DELETED

    }

}
