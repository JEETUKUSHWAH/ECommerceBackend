package com.e_commerce.ECommerceBackend.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;
@Entity
@Table(name = "user_refresh_tokens", indexes = {
        @Index(name ="refresh_tokens_token", columnList = "token", unique = true),
        @Index(name = "refresh_tokens_user_id_idx", columnList = "user_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID refreshTokenId;

    @ManyToOne(optional = false ,fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name ="token", nullable = false, updatable = false)
    private String token;

    @Column(name = "family_id", nullable = false)
    private UUID familyId;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean revoked = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name ="replaced_token")
    private String replacedToken;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

}
