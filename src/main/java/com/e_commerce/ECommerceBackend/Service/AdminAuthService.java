package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.Admin;
import com.e_commerce.ECommerceBackend.Entity.AdminRefreshToken;
import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Repository.AdminRefreshTokenRepository;
import com.e_commerce.ECommerceBackend.Repository.AdminRepository;
import com.e_commerce.ECommerceBackend.config.CookieConstants;
import com.e_commerce.ECommerceBackend.dto.Requests.AdminLoginRequest;
import com.e_commerce.ECommerceBackend.dto.Requests.AdminSignupRequest;
import com.e_commerce.ECommerceBackend.dto.response.AdminTokenResponse;
import com.e_commerce.ECommerceBackend.exception.AdminAlreadyExistsException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
public class AdminAuthService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private  JwtService jwtService;

    @Autowired
    private AdminRefreshTokenRepository adminRefreshTokenRepository;

    @Autowired
    private CookieService cookieService;

    private final AuthenticationManager adminAuthenticationManager;

    public AdminAuthService(@Qualifier("adminAuthenticationManager") AuthenticationManager adminAuthenticationManager       ){
        this.adminAuthenticationManager= adminAuthenticationManager;
    }

    public String signup(AdminSignupRequest request) {

        if (adminRepository.existsByAdminPrimaryEmail(request.adminPrimaryEmail())) {
            throw new AdminAlreadyExistsException(request.adminPrimaryEmail());
        }

        String passwordHash = passwordEncoder.encode(request.adminPassword());
        Admin admin = Admin.builder()
                .adminName(request.adminName())
                .adminPassword(passwordHash)
                .adminPrimaryEmail(request.adminPrimaryEmail())
                .adminContactNo(request.adminContactNo())
                .adminDOB(request.adminDOB())
                .adminAddress(request.adminAddress())
                .adminGender(request.adminGender())
                .mobileVerified(true)
                .adminRole("ROLE_ADMIN")
                .build();
        adminRepository.save(admin);

        return "Admin registered successfully";
    }

    public AdminTokenResponse login(@RequestBody AdminLoginRequest adminLoginRequest, HttpServletResponse response){

        Authentication authenticate = authenticate(adminLoginRequest);
        Admin admin = adminRepository.findByAdminPrimaryEmail(adminLoginRequest.adminEmail()).orElseThrow(() -> new BadCredentialsException("Invalid Email or Password"));
        admin.setLastLogin(LocalDateTime.now());
        if (admin.isAdminLocked()) {
            throw new DisabledException("Admin is disabled");
        }

        if (admin.getAdminStatus() == Admin.AdminStatus.BLOCKED){
            throw new DisabledException("The account has been blocked to due to security reasons, please contact customer care.");
        }

        if (admin.getAdminStatus() == Admin.AdminStatus.DELETED){
            throw new DisabledException("The account has been deleted, please create a new one.");
        }

        String token= UUID.randomUUID().toString();

        var adminRefreshToken = AdminRefreshToken.builder()
                .token(token)
                .admin(admin)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpiry()/1000))
                .revoked(false)
                .build();

        adminRefreshTokenRepository.save(adminRefreshToken);

        String accessToken = jwtService.generateAdminToken(adminLoginRequest.adminEmail(), admin.getAdminId(), admin.getAdminRole());
        String refreshToken = jwtService.generateAdminRefreshToken(admin.getAdminId(),adminLoginRequest.adminEmail(),admin.getAdminRole(), adminRefreshToken.getToken());

        cookieService.attachRefreshCookie(response, CookieConstants.ADMIN_COOKIE_NAME,refreshToken, CookieConstants.ADMIN_COOKIE_PATH,(int) jwtService.getRefreshExpiry()/1000  );
        cookieService.addNoStoreHeaders(response);

        return AdminTokenResponse.of(accessToken, refreshToken, jwtService.getAccessExpiry(), admin);
    }

    private Authentication authenticate(AdminLoginRequest adminLoginRequest) {
        try {

            return adminAuthenticationManager.authenticate(new UsernamePasswordAuthenticationToken(adminLoginRequest.adminEmail(), adminLoginRequest.password()));

        } catch (Exception e) {
            throw new BadCredentialsException("Invalid Username or Password !!");
        }
    }



}
