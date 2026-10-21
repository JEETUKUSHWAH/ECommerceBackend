package com.e_commerce.ECommerceBackend.Service.Impl;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.OtpUtils.OtpSender;
import com.e_commerce.ECommerceBackend.OtpUtils.OtpSenderProperties;
import com.e_commerce.ECommerceBackend.OtpUtils.OtpService;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.Service.UserService;
import com.e_commerce.ECommerceBackend.dto.Requests.*;
import com.e_commerce.ECommerceBackend.dto.redis.VerifiedPasswordChange;
import com.e_commerce.ECommerceBackend.dto.response.*;
import com.e_commerce.ECommerceBackend.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final OtpSender otpSender;
    private final OtpSenderProperties otpSenderProperties;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @Override
    public UserResponse updateUser(String phoneNumber, UserUpdateRequest userUpdateRequest) {

        User existingUser = userRepository
                .findByUserContactNo(phoneNumber).orElseThrow(() -> new UserNotExistsException(phoneNumber));
        existingUser.setUserName(userUpdateRequest.userName());
        existingUser.setUpdatedAt(LocalDateTime.now());
        existingUser.setUserGender(userUpdateRequest.gender());
        existingUser.setUserDOB(userUpdateRequest.dob());
        existingUser.setUserAltContactNo(userUpdateRequest.altContactNo());
        existingUser.setUserHouseNo(userUpdateRequest.userHouseNo());
        existingUser.setHomeLocality(userUpdateRequest.homeLocality());
        existingUser.setHomeDistrict(userUpdateRequest.homeDistrict());
        existingUser.setHomeCity(userUpdateRequest.homeCity());
        existingUser.setHomeZipCode(userUpdateRequest.homeZipCode());
        existingUser.setHomeState(userUpdateRequest.homeState());
        existingUser.setUserOfficeBuilding(userUpdateRequest.userOfficeBuilding());
        existingUser.setOfficeLocality(userUpdateRequest.officeLocality());
        existingUser.setOfficeApartment(userUpdateRequest.officeApartment());
        existingUser.setOfficeCompanyName(userUpdateRequest.officeCompanyName());
        existingUser.setOfficeDistrict(userUpdateRequest.officeDistrict());
        existingUser.setOfficeCity(userUpdateRequest.officeCity());
        existingUser.setOfficeZipCode(userUpdateRequest.officeZipCode());
        existingUser.setOfficeState(userUpdateRequest.officeState());

        userRepository.save(existingUser);

        return mapToResponse(existingUser);

    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getUserName(),
                user.getUserPrimaryEmail(),
                user.getUserContactNo(),
                user.getUserDOB(),
                user.getUserAltContactNo(),
                user.getUserGender(),
                user.getUserHouseNo(),
                user.getHomeLocality(),
                user.getHomeDistrict(),
                user.getHomeZipCode(),
                user.getHomeCity(),
                user.getHomeState(),
                user.getUserOfficeBuilding(),
                user.getOfficeLocality(),
                user.getOfficeApartment(),
                user.getOfficeCompanyName(),
                user.getOfficeDistrict(),
                user.getOfficeCity(),
                user.getOfficeZipCode(),
                user.getOfficeState()
        );
    }

    @Transactional
    @Override
    public PasswordChangeResponse initPasswordChange(String contact) {

        var user = userRepository.findByUserContactNo(contact).orElseThrow(() -> new UserNotExistsException(contact));

        UUID userId = user.getUserId();

        String otp = otpService.startPendingPasswordChange(contact, userId);

        otpSender.send(contact, otp);

        if (otpSenderProperties.isDevMode()) {
            return new PasswordChangeResponse(userId, contact, 180, otp);
        }
        return new PasswordChangeResponse(userId, contact, 180, "123456");
    }

    @Transactional
    @Override
    public PasswordChangeResponse resendPasswordChangeOtp(ResendOtpRequest request) {
        String otp = otpService.resendPasswordChangeOtp(request.mobileNo());
        otpSender.send(request.mobileNo(), otp);

        var user = userRepository.findByUserContactNo(request.mobileNo()).orElseThrow(() -> new UserNotExistsException(request.mobileNo()));

        UUID userId = user.getUserId();

        if (otpSenderProperties.isDevMode()) {
            return new PasswordChangeResponse(userId, request.mobileNo(), 180, otp);
        }

        return new PasswordChangeResponse(userId, request.mobileNo(), 180, "123456");
    }

    @Transactional
    @Override
    public PasswordChangeOtpVerifyResponse verifyPasswordChangeOtp(OtpVerifyRequest request) {
        String verificationToken = otpService.verifyPasswordChangeOtp(request.phoneNumber(), request.otp());
        return new PasswordChangeOtpVerifyResponse(request.phoneNumber(), verificationToken, 600);
    }

    @Transactional
    @Override
    public String completePasswordChange(NewPasswordEntriesRequest request) {
        VerifiedPasswordChange verifiedPasswordChange = otpService.getVerifiedPasswordChange(request.verificationToken());

        User user = userRepository.findByUserContactNo(verifiedPasswordChange.getPhoneNumber()).orElseThrow(() ->new UserNotExistsException(verifiedPasswordChange.getPhoneNumber()));

        if (!passwordEncoder.matches(request.oldPassword(), user.getUserPassword()) ){
            throw new PasswordChangeException("Current password is incorrect");
        }

        if (!request.newPassword().equals(request.confirmNewPassword())){
            throw new PasswordChangeException("New password and confirmation do not match");
        }

        if (passwordEncoder.matches(request.newPassword(), user.getUserPassword())){
            throw new PasswordChangeException("New password must be different from current password");
        }

        if (request.newPassword().length()<8){
            throw new PasswordChangeException("Password must contain at least 8 characters");
        }

        String encodedPassword = passwordEncoder.encode(request.newPassword());
        user.setUserPassword(encodedPassword);

        otpService.clearVerifiedSignup(request.verificationToken());
        userRepository.save(user);
        return "Password updated successfully";

    }

    @Transactional
    @Override
    public User getUser(Authentication authentication){
        return userRepository.findByUserContactNo(authentication.getName()).orElseThrow(() -> new UserNotExistsException("User not found."));
    }

}