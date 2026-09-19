package com.e_commerce.ECommerceBackend.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Service
@Slf4j
@Getter
@Setter
public class JwtService {

    private final long refreshExpiry;
    private final long accessExpiry;
    private final String secret;
    private final String issuer;

    public JwtService(
            @Value("${app.jwt.access-token-expiry-ms}") long accessExpiry,
            @Value("${app.jwt.refresh-token-expiry-ms}") long refreshExpiry,
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.issuer}") String issuer) {

        if (secret == null || secret.length() < 64) {
            throw new IllegalArgumentException("Invalid secret");
        }

        this.refreshExpiry = refreshExpiry;
        this.accessExpiry= accessExpiry;
        this.secret=secret;
        this.issuer=issuer;
    }

    private SecretKey signingKey() {
        byte[] keyBytes = Base64.getDecoder().decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(String userPhoneNumber, UUID userId, String userRole) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessExpiry);


        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(userPhoneNumber)
                .claims(Map.of(
                        "userId", userId,
                        "contact", userPhoneNumber,
                        "userRole", userRole,
                        "token_type", "user_access"
                ))
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey())
                .compact();
    }

    public String generateAdminToken(String adminPrimaryEmail, UUID adminId, String adminRole) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessExpiry);


        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(adminId.toString())
                .claims(Map.of(
                        "adminId", adminId,
                        "adminPrimaryEmail", adminPrimaryEmail,
                        "adminRole", adminRole,
                        "token_type", "admin_access"
                ))
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey())
                .compact();
    }

    public String generateRefreshToken(UUID userId, String userPhoneNumber, String userRole, String token) {
        return Jwts.builder()
                .id(token)
                .subject(userPhoneNumber)
                .claims(Map.of(
                        "userId", userId,
                        "email", userPhoneNumber,
                        "userRole", userRole,
                        "token_type", "user_refresh"
                ))
                .issuer(issuer)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpiry))
                .signWith(signingKey())
                .compact();
    }

    public String generateAdminRefreshToken(UUID adminId, String adminPrimaryEmail, String adminRole, String token) {
        return Jwts.builder()
                .id(token)
                .subject(adminId.toString())
                .claims(Map.of(
                        "adminId", adminId,
                        "email", adminPrimaryEmail,
                        "adminRole", adminRole,
                        "token_type", "admin_refresh"
                ))
                .issuer(issuer)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpiry))
                .signWith(signingKey())
                .compact();
    }

    public Jws<Claims> parse(String token) {
        return Jwts.parser().verifyWith(signingKey()).build()
                .parseSignedClaims(token);
    }

    public String extractPhoneNumber(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpirationSeconds() {
        return accessExpiry / 1000;
    }

    public boolean isAccessToken(String token) {
        Claims c = parse(token).getPayload();
        return "access".equals(c.get("typ"));
    }

    public String extractTokenType(String token) {

        Claims claims = Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.get("token_type", String.class);
    }


    public boolean isAdminRefreshToken(String token) {
        Claims c = parse(token).getPayload();
        return "admin_refresh".equals(c.get("token_type"));
    }

    public boolean isUserRefreshToken(String token) {
        Claims c = parse(token).getPayload();
        return "user_refresh".equals(c.get("token_type"));
    }

//    public UUID getUserId(String token) {
//        Claims c = parse(token).getPayload();
//        return UUID.fromString(c.getId());
//    }

    public String getUserContactNumber(String token) {
        Claims c = parse(token).getPayload();
        return (c.getSubject());
    }

    public UUID getAdminId(String token) {
        Claims c = parse(token).getPayload();
        return UUID.fromString(c.getSubject());
    }

    public String getToken(String token) {
        return parse(token).getPayload().getId();
    }
}
