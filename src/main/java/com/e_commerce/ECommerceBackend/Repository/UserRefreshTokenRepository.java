package com.e_commerce.ECommerceBackend.Repository;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Entity.UserRefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRefreshTokenRepository extends JpaRepository<UserRefreshToken, UUID> {

    Optional<UserRefreshToken> findByToken(String token);

    List<UserRefreshToken> findByUser(User user);

    void deleteByUser(User user);

    @Modifying
    @Transactional
    @Query("""
        UPDATE UserRefreshToken r
        SET r.revokedAt = :now,
            r.revoked = :revoked
        WHERE r.user.id = :userId
          AND r.revokedAt IS NULL
    """)
    void revokeAll(
            UUID userId,
            LocalDateTime now,
            boolean revoked
    );

}
