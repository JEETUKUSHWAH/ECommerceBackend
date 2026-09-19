package com.e_commerce.ECommerceBackend.Entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Builder
@Entity
@Getter
@Setter
@Table(name="user_details")
@NoArgsConstructor
@AllArgsConstructor
public class User {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userId;

    @Column(name = "username", nullable = false)
    private String userName;

    @Column(name = "user_password")
    private String userPassword;

    @Column(name = "user_email", unique = true)
    private String userPrimaryEmail;

    @Column(name = "user_contact_no", unique = true)
    private String userContactNo;

    @Column(name = "user_dob")
    private LocalDate userDOB;

    @Column(name = "user_alternate_no")
    private String userAltContactNo;

    @Column(name = "user_gender")
    private String userGender;

    @Column(name = "user_house_no")
    private String userHouseNo;

    @Column(name = "home_locality")
    private String homeLocality;

    @Column(name = "home_district")
    private String homeDistrict;

    @Column(name = "home_city")
    private String homeCity;

    @Column(name = "home_zipcode")
    private String homeZipCode;

    @Column(name = "home_state")
    private String homeState;

    @Column(name = "user_office_building")
    private String userOfficeBuilding;

    @Column(name = "office_locality")
    private String officeLocality;

    @Column(name = "office_apartment")
    private String officeApartment;

    @Column(name = "office_company_name")
    private String officeCompanyName;

    @Column(name = "office_district")
    private String officeDistrict;

    @Column(name = "office_city")
    private String officeCity;

    @Column(name = "office_zipcode")
    private String officeZipCode;

    @Column(name = "office_state")
    private String officeState;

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

    @Column(name = "profile_completed")
    private boolean profileCompleted;

    @Column(name = "failed_attempts")
    @Builder.Default
    private Integer failedAttempts = 0;
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "user_status", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private UserStatus userStatus = UserStatus.PENDING_OTP;


    @Column(name = "user_role")
    private String userRole ="ROLE_CUSTOMER";

    @UpdateTimestamp
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Version
    private Long version ;


    public enum UserStatus {

        PENDING_OTP,
        PROFILE_PENDING,
        ACTIVE,
        BLOCKED,
        DELETED

    }


    public boolean isUserLocked() {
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
        return userStatus == UserStatus.BLOCKED || userStatus == UserStatus.DELETED;
    }


    public String createHomeAddress(String userHouseNo, String homeLocality, String homeCity, String homeDistrict , String homeState,String homeZipCode){
        return userHouseNo+", "+homeLocality+", "+homeCity+", "+homeDistrict+", "+homeState+", "+homeZipCode;
    }

    public String createOfficeAddress(String officeApartment,String userOfficeBuilding,String officeCompanyName,String officeLocality,String officeCity,String officeDistrict,String officeState,String officeZipCode){
        return officeApartment+", "+userOfficeBuilding+", "+officeCompanyName+", "+officeLocality+", "+officeCity+", "+officeDistrict+", "+officeState+", "+officeZipCode;
    }

}
