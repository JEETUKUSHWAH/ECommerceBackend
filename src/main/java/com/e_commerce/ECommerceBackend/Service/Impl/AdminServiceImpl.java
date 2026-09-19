package com.e_commerce.ECommerceBackend.Service.Impl;

import com.e_commerce.ECommerceBackend.Entity.Admin;
import com.e_commerce.ECommerceBackend.Entity.DeletedUser;
import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Entity.UserRefreshToken;
import com.e_commerce.ECommerceBackend.Repository.AdminRepository;
import com.e_commerce.ECommerceBackend.Repository.DeletedUserRepository;
import com.e_commerce.ECommerceBackend.Repository.UserRefreshTokenRepository;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.Service.AdminService;
import com.e_commerce.ECommerceBackend.dto.response.AdminResponseDTO;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.dto.response.UserBlockOrUnblockResponse;
import com.e_commerce.ECommerceBackend.dto.response.UserResponseDTO;
import com.e_commerce.ECommerceBackend.exception.AdminNotExistsException;
import com.e_commerce.ECommerceBackend.exception.UserActiveException;
import com.e_commerce.ECommerceBackend.exception.UserAlreadyExistsExceptionWithEmail;
import com.e_commerce.ECommerceBackend.exception.UserNotExistsException;
import com.e_commerce.ECommerceBackend.helpers.UserHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class    AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final DeletedUserRepository deletedUserRepository;
    private final UserRefreshTokenRepository userRefreshTokenRepository;

    @Transactional(readOnly = true)
    @Override
    public PageResponse<AdminResponseDTO> getAllAdmins(Pageable pageable) {
        Page<Admin> page =adminRepository.findAll(pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    private AdminResponseDTO toResponse(Admin admin) {

        return new AdminResponseDTO(
                admin.getAdminId(),
                admin.getAdminName(),
                admin.getAdminPassword(),
                admin.getAdminPrimaryEmail(),
                admin.getAdminContactNo(),
                admin.getAdminDOB(),
                admin.getAdminAddress(),
                admin.getAdminGender(),
                admin.getLastLogin(),
                admin.getCreatedAt(),
                admin.getUpdatedAt(),
                admin.isMobileVerified(),
                admin.getFailedAttempts(),
                admin.getLockedUntil(),
                admin.getAdminStatus(),
                admin.getAdminRole(),
                admin.getExpiresAt()

        );
    }

    @Transactional
    @Override
    public User getUserByEmail(String email) {
        return userRepository
                .findByUserPrimaryEmail(email)
                .orElseThrow(() -> new UserAlreadyExistsExceptionWithEmail(email));
    }

    @Transactional
    @Override
    public User getUserByContactNo(String userContact) {
        return userRepository.findByUserContactNo(userContact).orElseThrow(() -> new UserNotExistsException(userContact));
    }

    @Transactional(readOnly = true)
    @Override
    public String deleteUser(String contactNo) {
        User user = userRepository.findByUserContactNo(contactNo).orElseThrow(() -> new UserNotExistsException(contactNo));
        List<UserRefreshToken> userRefreshToken = userRefreshTokenRepository.findByUser(user);

        DeletedUser deletedUser = DeletedUser.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .userPassword(user.getUserPassword())
                .userPrimaryEmail(user.getUserPrimaryEmail())
                .userContactNo(user.getUserContactNo())
                .userGender(user.getUserGender())
                .userDOB(user.getUserDOB())
                .userAltContactNo(user.getUserAltContactNo())
                .userHomeAddress(user.createHomeAddress(user.getUserHouseNo(),user.getHomeLocality(),user.getHomeCity(),user.getHomeDistrict(),user.getHomeState(),user.getHomeZipCode()))
                .userOfficeAddress(user.createOfficeAddress(user.getOfficeApartment(), user.getUserOfficeBuilding(), user.getOfficeCompanyName(),user.getOfficeLocality(),user.getOfficeCity(),user.getOfficeDistrict(), user.getOfficeState(), user.getOfficeZipCode()))
                .lastLogin(user.getLastLogin())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
        userRefreshTokenRepository.deleteByUser(userRefreshToken.getFirst().getUser());
        deletedUserRepository.save(deletedUser);
        userRepository.delete(user);
        return "User deleted successfully.";
    }

    @Transactional
    @Override
    public User getUserById(String userId) {
        return userRepository.findById(UserHelper.parseUUID(userId)).orElseThrow(() -> new UserNotExistsException(userId));
    }


    @Transactional(readOnly = true)
    @Override
    public PageResponse<UserResponseDTO> getAllUsers(Pageable pageable) {
        Page<User> page =userRepository.findAll(pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    private UserResponseDTO toResponse(User user) {

        return UserResponseDTO.of(
                user.getUserId(),
                user.getUserName(),
                user.getUserPassword(),
                user.getUserPrimaryEmail(),
                user.getUserContactNo(),
                user.getUserDOB(),
                user.getUserAltContactNo(),
                user.getUserGender(),
                user.getUserHouseNo(),
                user.getHomeLocality(),
                user.getHomeDistrict(),
                user.getHomeCity(),
                user.getHomeZipCode(),
                user.getHomeState(),
                user.getUserOfficeBuilding(),
                user.getOfficeLocality(),
                user.getOfficeApartment(),
                user.getOfficeCompanyName(),
                user.getOfficeDistrict(),
                user.getOfficeCity(),
                user.getOfficeZipCode(),
                user.getOfficeState(),
                user.getLastLogin(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.isMobileVerified(),
                user.isProfileCompleted(),
                user.getFailedAttempts(),
                user.getLockedUntil(),
                user.getUserStatus(),
                user.getUserRole(),
                user.getExpiresAt());

    }

    @Transactional
    @Override
    public UserBlockOrUnblockResponse blockUser(String contact) {
        User user = userRepository.findByUserContactNo(contact).orElseThrow(() -> new UserNotExistsException(contact));

        user.setUserStatus(User.UserStatus.BLOCKED);
        userRepository.save(user);

        return UserBlockOrUnblockResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .userEmail(user.getUserPrimaryEmail())
                .contactNumber(user.getUserContactNo())
                .message("User blocked successfully.")
                .build();

    }

    @Transactional
    @Override
    public UserBlockOrUnblockResponse unblockUser(String contact) {
        User user = userRepository.findByUserContactNo(contact).orElseThrow(() -> new UserNotExistsException(contact));

        if(user.getUserStatus()== User.UserStatus.ACTIVE){
            throw new UserActiveException(contact);
        }

        user.setUserStatus(User.UserStatus.ACTIVE);
        userRepository.save(user);

        return UserBlockOrUnblockResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .userEmail(user.getUserPrimaryEmail())
                .contactNumber(user.getUserContactNo())
                .message("User unblocked successfully.")
                .build();

    }

    @Transactional
    @Override
    public String deleteAdmin(String email) {

        Admin admin =adminRepository.findByAdminPrimaryEmail(email).orElseThrow(()-> new AdminNotExistsException(email));

        adminRepository.delete(admin);
        return "Admin deleted successfully";

    }

}
