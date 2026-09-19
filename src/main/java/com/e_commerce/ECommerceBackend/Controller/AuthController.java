package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Entity.UserRefreshToken;
import com.e_commerce.ECommerceBackend.Repository.UserRefreshTokenRepository;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.Service.AuthService;
import com.e_commerce.ECommerceBackend.Service.CookieService;
import com.e_commerce.ECommerceBackend.Service.JwtService;
import com.e_commerce.ECommerceBackend.config.CookieConstants;
import com.e_commerce.ECommerceBackend.dto.Requests.*;
import com.e_commerce.ECommerceBackend.dto.response.*;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private CookieService cookieService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRefreshTokenRepository userRefreshTokenRepository;


    /**
     * Step 1 - Signup with phone number + password.
     * Generates an OTP, stores a pending session in Redis, and "sends" the OTP via SMS.
     */
    @Transactional
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignupResponse>> signup(@Valid @RequestBody SignupRequest request) {
        SignupResponse response = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("OTP sent successfully. Please verify to continue.", response));
    }

    /**
     * Resend a new OTP for a phone number with an active pending signup.
     */
    @Transactional
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<SignupResponse>> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        SignupResponse response = authService.resendOtp(request);
        return ResponseEntity.ok(ApiResponse.success("OTP resent successfully.", response));
    }

    /**
     * Step 2 - Verify the OTP. Returns a short-lived verification token
     * required to complete the profile in step 3.
     */
    @Transactional
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<OtpVerifyResponse>> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        OtpVerifyResponse response = authService.verifyOtp(request);
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully.", response));
    }

    /**
     * Step 3 - Fill remaining profile details to finalize registration.
     * Requires the verificationToken obtained from /verify-otp.
     */
    @Transactional
    @PostMapping("/complete-profile")
    public ResponseEntity<ApiResponse<User>> completeProfile(@Valid @RequestBody CompleteProfileRequest request) {
        User response = authService.completeProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration completed successfully.", response));
    }


    @Transactional
    @PostMapping("/login")
    public  ResponseEntity<ApiResponse<Object>> login(@Valid @RequestBody UserLoginRequest userLoginRequest, HttpServletResponse response) throws Exception {
        return ResponseEntity.ok(ApiResponse.success(authService.login(userLoginRequest, response)));
    }

    @Transactional
    @PostMapping("/refresh")
    public ResponseEntity<UserTokenResponse> refreshToken(
            @RequestBody(required = false) UserTokenRequest body,
            HttpServletResponse response,
            HttpServletRequest request
    ) throws InterruptedException {


        //Thread.sleep(5000);

        String refreshToken = readUserRefreshTokenFromRequest(body, request, CookieConstants.USER_COOKIE_NAME).orElseThrow(() -> new BadCredentialsException("Refresh token is missing"));


        if(!jwtService.isUserRefreshToken(refreshToken)){
            throw new BadCredentialsException("Invalid Refresh Token Type");
        }

        String token = jwtService.getToken(refreshToken);
        String contactNumber = jwtService.getUserContactNumber(refreshToken);
        UserRefreshToken storedRefreshToken = userRefreshTokenRepository.findByToken(token).orElseThrow(() -> new BadCredentialsException("Refresh token not recognized"));

        if(storedRefreshToken.isRevoked()){
            throw new BadCredentialsException("Refresh token expired or revoked");
        }

        if(storedRefreshToken.getExpiresAt().isBefore(LocalDateTime.now())){
            throw new BadCredentialsException("Refresh token expired");
        }

        if(!storedRefreshToken.getUser().getUserContactNo().equals(contactNumber)){
            throw new BadCredentialsException("Refresh token does not belong to this user");
        }

        UUID oldFamilyId= storedRefreshToken.getFamilyId();

        //refresh token ko rotate:
        storedRefreshToken.setRevoked(true);
        storedRefreshToken.setRevokedAt(LocalDateTime.now());
        String newToken= UUID.randomUUID().toString();
        storedRefreshToken.setReplacedToken(newToken);
        userRefreshTokenRepository.save(storedRefreshToken);

        User user = storedRefreshToken.getUser();

        var newRefreshTokenOb = UserRefreshToken.builder()
                .token(newToken)
                .user(user)
                .familyId(oldFamilyId)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpiry()/1000))
                .revoked(false)
                .build();

        userRefreshTokenRepository.save(newRefreshTokenOb);
        String newAccessToken= jwtService.generateToken(user.getUserContactNo(), user.getUserId(), user.getUserRole());
        String newRefreshToken = jwtService.generateRefreshToken(user.getUserId(), user.getUserContactNo(), user.getUserRole() ,newRefreshTokenOb.getToken());


        cookieService.attachRefreshCookie(response, CookieConstants.USER_COOKIE_NAME,newRefreshToken, CookieConstants.USER_COOKIE_PATH,(int) jwtService.getRefreshExpiry()/1000);
        cookieService.addNoStoreHeaders(response);
        return ResponseEntity.ok(UserTokenResponse.of(newAccessToken, newRefreshToken, jwtService.getAccessExpiry(), user));

    }

    @Transactional
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        readUserRefreshTokenFromRequest(null, request, CookieConstants.USER_COOKIE_NAME).ifPresent(token -> {
            try {
                if (jwtService.isUserRefreshToken(token)) {
                    String jti = jwtService.getToken(token);
                    userRefreshTokenRepository.findByToken(jti).ifPresent(rt -> {
                        rt.setRevoked(true);
                        rt.setRevokedAt(LocalDateTime.now());
                        userRefreshTokenRepository.save(rt);
                    });
                }
            } catch (JwtException ignored) {
            }
        });

        // Use CookieUtil (same behavior)
        cookieService.clearRefreshCookie(response, CookieConstants.USER_COOKIE_NAME, CookieConstants.USER_COOKIE_PATH );
        cookieService.addNoStoreHeaders(response);
        SecurityContextHolder.clearContext();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Transactional
    @PostMapping("/logout/all-devices")
    public ResponseEntity<Void> logoutAllDevices(HttpServletRequest request, HttpServletResponse response){

        readUserRefreshTokenFromRequest(null, request, CookieConstants.USER_COOKIE_NAME).ifPresent(token -> {
            try {
                if (jwtService.isUserRefreshToken(token)) {
                    String userContact =jwtService.getUserContactNumber(token);
                    UUID userId =authService.getUserIdFromUserContact(userContact);
                    userRefreshTokenRepository.revokeAll(userId, LocalDateTime.now(), true);
                }
            } catch (JwtException ignored) {
            }
        });

        // Use CookieUtil (same behavior)
        cookieService.clearRefreshCookie(response, CookieConstants.USER_COOKIE_NAME, CookieConstants.USER_COOKIE_PATH );
        cookieService.addNoStoreHeaders(response);
        SecurityContextHolder.clearContext();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();

    }



    private Optional<String> readUserRefreshTokenFromRequest(UserTokenRequest body, HttpServletRequest request, String name) {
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
