package com.e_commerce.ECommerceBackend.Entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Entity
@Getter
@Setter
@Table(name="deleted_user_details")
@NoArgsConstructor
@AllArgsConstructor
public class DeletedUser {

    @Id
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

    @Column(name ="user_address")
    private String userHomeAddress;

    @Column(name = "user_office_address")
    private String userOfficeAddress;

    @Column(name = "last_login", updatable = false)
    private LocalDateTime lastLogin;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", updatable = false)
    private LocalDateTime updatedAt;

    @Version
    private Long version ;

}
