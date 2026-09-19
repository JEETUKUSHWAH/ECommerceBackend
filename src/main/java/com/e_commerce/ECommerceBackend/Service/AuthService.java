package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Entity.UserRefreshToken;
import com.e_commerce.ECommerceBackend.OtpUtils.OtpSender;
import com.e_commerce.ECommerceBackend.OtpUtils.OtpService;
import com.e_commerce.ECommerceBackend.Repository.UserRefreshTokenRepository;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.OtpUtils.OtpSenderProperties;
import com.e_commerce.ECommerceBackend.config.CookieConstants;
import com.e_commerce.ECommerceBackend.dto.Requests.*;
import com.e_commerce.ECommerceBackend.dto.redis.VerifiedSignup;
import com.e_commerce.ECommerceBackend.dto.response.*;
import com.e_commerce.ECommerceBackend.exception.UserAlreadyExistsException;
import com.e_commerce.ECommerceBackend.exception.UserNotExistsException;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.UUID;


@Service
@Slf4j
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OtpService otpService;

    @Autowired
    private OtpSender otpSender;

    @Autowired
    private OtpSenderProperties otpSenderProperties;

    @Autowired
    private  JwtService jwtService;

    @Autowired
    private UserRefreshTokenRepository userRefreshTokenRepository;

    @Autowired
    private CookieService cookieService;

    private final AuthenticationManager userAuthenticationManager;

    public AuthService(@Qualifier("userAuthenticationManager") AuthenticationManager userAuthenticationManager){
        this.userAuthenticationManager = userAuthenticationManager;
    }


    /**
     * Step 1: phone number + password.
     * Validates the phone isn't already registered, hashes the password,
     * stores a pending signup session in Redis, generates + "sends" an OTP.
     */
    public SignupResponse signup(SignupRequest request) {
        if (userRepository.existsByUserContactNo(request.userMobileNo())) {
            throw new UserAlreadyExistsException(request.userMobileNo());
        }

        String passwordHash = passwordEncoder.encode(request.userPassword());
        String otp = otpService.startPendingSignup(request.userName(),request.userMobileNo(), passwordHash);

        otpSender.send(request.userMobileNo(), otp);

        SignupResponse.SignupResponseBuilder response = SignupResponse.builder()
                .userName(request.userName())
                .phoneNumber(request.userMobileNo())
                .otpExpiresInSeconds(300);

        if (otpSenderProperties.isDevMode()) {
            response.devOtp(otp);
        }

        return response.build();
    }

    /** Resends a fresh OTP for a phone number that already has a pending signup. */
    public SignupResponse resendOtp(ResendOtpRequest request) {
        String otp = otpService.resendOtp(request.mobileNo());
        otpSender.send(request.mobileNo(), otp);

        SignupResponse.SignupResponseBuilder response = SignupResponse.builder()
                .phoneNumber(request.mobileNo())
                .otpExpiresInSeconds(300);

        if (otpSenderProperties.isDevMode()) {
            response.devOtp(otp);
        }

        return response.build();
    }

    /**
     * Step 2: OTP verification.
     * On success, issues a short-lived verification token used to complete the profile.
     */
    public OtpVerifyResponse verifyOtp(OtpVerifyRequest request) {
        String verificationToken = otpService.verifyOtp(request.phoneNumber(), request.otp());
        return OtpVerifyResponse.builder()
                .verificationToken(verificationToken)
                .expiresInSeconds(900)
                .build();
    }

    /**
     * Step 3: fill remaining profile details and finalize registration.
     * Creates the User row, clears the Redis session, and issues a JWT.
     */
    @Transactional
    public User completeProfile(CompleteProfileRequest request) {
        VerifiedSignup verifiedSignup = otpService.getVerifiedSignup(request.verificationToken());

        // Re-check uniqueness in case of a race between two parallel signups.
        if (userRepository.existsByUserContactNo(verifiedSignup.getPhoneNumber())) {
            otpService.clearVerifiedSignup(request.verificationToken());
            throw new UserAlreadyExistsException(verifiedSignup.getPhoneNumber());
        }

            User user = User.builder()
                .userName(verifiedSignup.getUserName())
                .userContactNo(verifiedSignup.getPhoneNumber())
                .userPassword(verifiedSignup.getPasswordHash())
                .userPrimaryEmail(request.email())
                .userDOB(request.dob())
                .userAltContactNo(request.altContactNo())
                .userHouseNo(request.userHouseNo())
                .homeLocality(request.homeLocality())
                .homeCity(request.homeCity())
                .homeDistrict(request.homeDistrict())
                .homeState(request.homeState())
                .homeZipCode(request.homeZipCode())
                .officeApartment(request.officeApartment())
                .officeCompanyName(request.officeCompanyName())
                .officeLocality(request.officeLocality())
                .userOfficeBuilding(request.userOfficeBuilding())
                .officeCity(request.officeCity())
                .officeZipCode(request.officeZipCode())
                .officeDistrict(request.officeDistrict())
                .officeState(request.officeState())
                .userGender(request.gender())
                .userStatus(User.UserStatus.ACTIVE)
                .mobileVerified(true)
                .profileCompleted(true)
                .userRole("ROLE_CUSTOMER")
                        .build();


        otpService.clearVerifiedSignup(request.verificationToken());
        return  userRepository.save(user);

    }

    public UserTokenResponse login(@RequestBody UserLoginRequest userLoginRequest, HttpServletResponse response){

        Authentication authenticate = authenticate(userLoginRequest);
        User user = userRepository.findByUserContactNo(userLoginRequest.userMobileNo()).orElseThrow(() -> new BadCredentialsException("Invalid Email or Password"));
        if (user.isUserLocked()) {
            throw new DisabledException("User is disabled");
        }

        if (user.getUserStatus() == User.UserStatus.BLOCKED){
            throw new DisabledException("The account has been blocked to due to security reasons, please contact customer care.");
        }

        if (user.getUserStatus() == User.UserStatus.DELETED){
            throw new DisabledException("The account has been deleted, please create a new one.");
        }

        user.setLastLogin(LocalDateTime.now());

        String token= UUID.randomUUID().toString();
        UUID familyId = UUID.randomUUID();

        var userRefreshToken = UserRefreshToken.builder()
                .token(token)
                .familyId(familyId)
                .user(user)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusSeconds(jwtService.getRefreshExpiry()/1000))
                .revoked(false)
                .build();

        userRefreshTokenRepository.save(userRefreshToken);

        String accessToken = jwtService.generateToken(userLoginRequest.userMobileNo(), user.getUserId(), user.getUserRole());
        String refreshToken = jwtService.generateRefreshToken(user.getUserId(),userLoginRequest.userMobileNo(), user.getUserRole(), userRefreshToken.getToken());

        cookieService.attachRefreshCookie(response, CookieConstants.USER_COOKIE_NAME,refreshToken, CookieConstants.USER_COOKIE_PATH,(int) jwtService.getRefreshExpiry()/1000  );
        cookieService.addNoStoreHeaders(response);

        return UserTokenResponse.of(accessToken, refreshToken, jwtService.getAccessExpiry(), user);
    }

    private Authentication authenticate(UserLoginRequest userLoginRequest) {
        try {

            return userAuthenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userLoginRequest.userMobileNo(), userLoginRequest.password()));

        } catch (Exception e) {
            throw new BadCredentialsException("Invalid Username or Password !!");
        }
    }

    public UUID getUserIdFromUserContact(String contact){
        User user = userRepository.findByUserContactNo(contact).orElseThrow(() -> new UserNotExistsException(contact));
        return user.getUserId();
    }

}
