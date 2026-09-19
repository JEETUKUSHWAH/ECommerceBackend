package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.Service.UserService;
import com.e_commerce.ECommerceBackend.Service.UserUserDetailsService;
import com.e_commerce.ECommerceBackend.config.AppConstants;
import com.e_commerce.ECommerceBackend.dto.Requests.*;
import com.e_commerce.ECommerceBackend.dto.response.*;
import com.e_commerce.ECommerceBackend.exception.ApiException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('"+ AppConstants.CUSTOMER_ROLE +"')")
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> me(Authentication authentication) {
        log.debug(authentication.getName());
        String phoneNumber = authentication.getName();
        User user = userRepository.findByUserContactNo(phoneNumber)
                .orElseThrow(() -> new ApiException(
                        "User not found", org.springframework.http.HttpStatus.NOT_FOUND));

        UserResponse response = UserResponse.builder()
                .userContactNo(user.getUserContactNo())
                .userName(user.getUserName())
                .userPrimaryEmail(user.getUserPrimaryEmail())
                .userDOB(user.getUserDOB())
                .userGender(user.getUserGender())
                .userAltContactNo(user.getUserAltContactNo())
                .userHouseNo(user.getUserHouseNo())
                .homeLocality(user.getHomeLocality())
                .homeDistrict(user.getHomeDistrict())
                .homeCity(user.getHomeCity())
                .homeZipCode(user.getHomeZipCode())
                .homeState(user.getHomeState())
                .userOfficeBuilding(user.getUserOfficeBuilding())
                .officeLocality(user.getOfficeLocality())
                .officeApartment(user.getOfficeApartment())
                .officeCompanyName(user.getOfficeCompanyName())
                .officeDistrict(user.getOfficeDistrict())
                .officeCity(user.getOfficeCity())
                .officeZipCode(user.getOfficeZipCode())
                .officeState(user.getOfficeState())
                .build();

        return ResponseEntity.ok(ApiResponse.success("User fetched successfully", response));
    }

    //update user
    //api/users/update
    @PutMapping("/me/update")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(Authentication authentication, @Valid @RequestBody UserUpdateRequest userUpdateRequest) {
        UserResponse response = userService.updateUser(authentication.getName(), userUpdateRequest);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/me/change-password")
    public ResponseEntity<ApiResponse<PasswordChangeResponse>> initPasswordChange(Authentication authentication){
        PasswordChangeResponse response= userService.initPasswordChange(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Transactional
    @PostMapping("/me/resend-password-change-otp")
    public ResponseEntity<ApiResponse<PasswordChangeResponse>> resendPasswordChangeOtp(@Valid @RequestBody ResendOtpRequest request) {
        PasswordChangeResponse response = userService.resendPasswordChangeOtp(request);
        return ResponseEntity.ok(ApiResponse.success("OTP resent successfully.", response));
    }

    @Transactional
    @PostMapping("/me/verify-password-change-otp")
    public ResponseEntity<ApiResponse<PasswordChangeOtpVerifyResponse>> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        PasswordChangeOtpVerifyResponse response = userService.verifyPasswordChangeOtp(request);
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully.", response));
    }

    @Transactional
    @PatchMapping("/me/new-password-entry")
    public ResponseEntity<ApiResponse<String>> newPasswordEntry(@Valid @RequestBody NewPasswordEntriesRequest request) {
        String response = userService.completePasswordChange(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Password changed successfully.", response));
    }

}
