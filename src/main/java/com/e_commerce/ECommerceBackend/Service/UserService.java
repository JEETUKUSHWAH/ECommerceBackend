package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.dto.Requests.NewPasswordEntriesRequest;
import com.e_commerce.ECommerceBackend.dto.Requests.OtpVerifyRequest;
import com.e_commerce.ECommerceBackend.dto.Requests.ResendOtpRequest;
import com.e_commerce.ECommerceBackend.dto.Requests.UserUpdateRequest;
import com.e_commerce.ECommerceBackend.dto.response.*;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;

public interface UserService {

    UserResponse updateUser(String phoneNumber, UserUpdateRequest request);

    PasswordChangeResponse initPasswordChange(String contact);

    PasswordChangeResponse resendPasswordChangeOtp(ResendOtpRequest request);

    PasswordChangeOtpVerifyResponse verifyPasswordChangeOtp(OtpVerifyRequest request);

    @Transactional
    String completePasswordChange(NewPasswordEntriesRequest request);

    @Transactional
    User getUser(Authentication authentication);
}
