package com.e_commerce.ECommerceBackend.Service;


import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.dto.response.AdminResponseDTO;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.dto.response.UserBlockOrUnblockResponse;
import com.e_commerce.ECommerceBackend.dto.response.UserResponseDTO;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface AdminService {

    @Transactional(readOnly = true)
    PageResponse<AdminResponseDTO> getAllAdmins(Pageable pageable);

    @Transactional
    User getUserByEmail(String email);

    @Transactional
    User getUserByContactNo(String userContact);

    @Transactional(readOnly = true)
    String deleteUser(String contactNo);

    @Transactional
    User getUserById(String userId);

    @Transactional(readOnly = true)
    PageResponse<UserResponseDTO> getAllUsers(Pageable pageable);

    @Transactional
    UserBlockOrUnblockResponse blockUser(String contact);

    @Transactional
    UserBlockOrUnblockResponse unblockUser(String contact);

    @Transactional
    String deleteAdmin(String email);
}
