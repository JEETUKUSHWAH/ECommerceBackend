package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Entity.Admin;
import com.e_commerce.ECommerceBackend.Entity.AdminRefreshToken;
import com.e_commerce.ECommerceBackend.Repository.AdminRefreshTokenRepository;
import com.e_commerce.ECommerceBackend.Service.AdminAuthService;
import com.e_commerce.ECommerceBackend.Service.CookieService;
import com.e_commerce.ECommerceBackend.Service.JwtService;
import com.e_commerce.ECommerceBackend.config.CookieConstants;
import com.e_commerce.ECommerceBackend.dto.Requests.AdminLoginRequest;
import com.e_commerce.ECommerceBackend.dto.Requests.AdminSignupRequest;
import com.e_commerce.ECommerceBackend.dto.Requests.AdminTokenRequest;
import com.e_commerce.ECommerceBackend.dto.response.AdminTokenResponse;
import com.e_commerce.ECommerceBackend.dto.response.ApiResponse;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    @Autowired
    private AdminAuthService adminAuthService;

    @Autowired
    private CookieService cookieService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AdminRefreshTokenRepository adminRefreshTokenRepository;


    @Transactional
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<String>> signup(@Valid @RequestBody AdminSignupRequest request) {
        String response = adminAuthService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @Transactional
    @PostMapping("/login")
    public  ResponseEntity<ApiResponse<Object>> login(@Valid @RequestBody AdminLoginRequest adminLoginRequest, HttpServletResponse response) throws Exception {
        return ResponseEntity.ok(ApiResponse.success(adminAuthService.login(adminLoginRequest, response)));
    }

    @Transactional
    @PostMapping("/refresh")
    public ResponseEntity<AdminTokenResponse> refreshToken(
            @RequestBody(required = false) AdminTokenRequest body,
            HttpServletResponse response,
            HttpServletRequest request
    ) throws InterruptedException {


        //Thread.sleep(5000);

        String refreshToken = readAdminRefreshTokenFromRequest(body, request, CookieConstants.ADMIN_COOKIE_NAME).orElseThrow(() -> new BadCredentialsException("Refresh token is missing"));


        if(!jwtService.isAdminRefreshToken(refreshToken)){
            throw new BadCredentialsException("Invalid Refresh Token Type");
        }

        String token = jwtService.getToken(refreshToken);
        UUID adminId = jwtService.getAdminId(refreshToken);
        AdminRefreshToken storedRefreshToken = adminRefreshTokenRepository.findByToken(token).orElseThrow(() -> new BadCredentialsException("Refresh token not recognized"));

        if(storedRefreshToken.isRevoked()){
            throw new BadCredentialsException("Refresh token expired or revoked");
        }

        if(storedRefreshToken.getExpiresAt().isBefore(LocalDateTime.now())){
            throw new BadCredentialsException("Refresh token expired");
        }

        if(!storedRefreshToken.getAdmin().getAdminId().equals(adminId)){
            throw new BadCredentialsException("Refresh token does not belong to this user");
        }

        //refresh token ko rotate:
        storedRefreshToken.setRevoked(true);
        String newToken= UUID.randomUUID().toString();
        storedRefreshToken.setReplacedToken(newToken);
        adminRefreshTokenRepository.save(storedRefreshToken);

        Admin admin = storedRefreshToken.getAdmin();

        var newRefreshTokenOb = AdminRefreshToken.builder()
                .token(newToken)
                .admin(admin)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpiry()/1000))
                .revoked(false)
                .build();

        adminRefreshTokenRepository.save(newRefreshTokenOb);
        String newAccessToken= jwtService.generateAdminToken(admin.getAdminPrimaryEmail(), admin.getAdminId(), admin.getAdminRole());
        String newRefreshToken = jwtService.generateAdminRefreshToken(admin.getAdminId(), admin.getAdminPrimaryEmail(), admin.getAdminRole() ,newRefreshTokenOb.getToken());


        cookieService.attachRefreshCookie(response, CookieConstants.ADMIN_COOKIE_NAME,newRefreshToken, CookieConstants.ADMIN_COOKIE_PATH,(int) jwtService.getRefreshExpiry()/1000);
        cookieService.addNoStoreHeaders(response);
        return ResponseEntity.ok(AdminTokenResponse.of(newAccessToken, newRefreshToken, jwtService.getAccessExpiry(), admin));

    }

    @Transactional
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        readAdminRefreshTokenFromRequest(null, request, CookieConstants.ADMIN_COOKIE_NAME).ifPresent(token -> {
            try {
                if (jwtService.isAdminRefreshToken(token)) {
                    String jti = jwtService.getToken(token);
                    adminRefreshTokenRepository.findByToken(jti).ifPresent(rt -> {
                        rt.setRevoked(true);
                        adminRefreshTokenRepository.save(rt);
                    });
                }
            } catch (JwtException ignored) {
            }
        });

        // Use CookieUtil (same behavior)
        cookieService.clearRefreshCookie(response, CookieConstants.ADMIN_COOKIE_NAME, CookieConstants.ADMIN_COOKIE_PATH );
        cookieService.addNoStoreHeaders(response);
        SecurityContextHolder.clearContext();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }



    private Optional<String> readAdminRefreshTokenFromRequest(AdminTokenRequest body, HttpServletRequest request, String name) {
//            1. prefer reading refresh token from cookie
        if (request.getCookies() != null) {

            Optional<String> fromCookie = Arrays.stream(request.getCookies())
                    .filter(c -> c.getName().equals(name))
                    .map(Cookie::getValue)
                    .filter(v -> !v.isBlank())
                    .findFirst();

            if (fromCookie.isPresent()) {
                return fromCookie;
            }


        }

        // 2 body:
//        if (body != null && body.refreshToken() != null && !body.refreshTok   en().isBlank()) {
//            return Optional.of(body.refreshToken());
//        }

        //3. custom header
//        String refreshHeader = request.getHeader("X-Refresh-Token");
//        if (refreshHeader != null && !refreshHeader.isBlank()) {
//            return Optional.of(refreshHeader.trim());
//        }

        //Authorization = Bearer <token>
//        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
//        if (authHeader != null && authHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
//            String candidate = authHeader.substring(7).trim();
//            if (!candidate.isEmpty()) {
//                try {
//                    if (jwtService.isRefreshToken(candidate)) {
//                        return Optional.of(candidate);
//                    }
//                } catch (Exception ignored) {
//                }
//            }
//        }

        return Optional.empty();


    }

}
