package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Entity.DeletedUser;
import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Service.AdminService;
import com.e_commerce.ECommerceBackend.Service.DeletedUserService;
import com.e_commerce.ECommerceBackend.config.AppConstants;
import com.e_commerce.ECommerceBackend.dto.response.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('"+ AppConstants.ADMIN_ROLE +"')")
public class AdminController {


    @Autowired
    private DeletedUserService deletedUserService;

    @Autowired
    private AdminService adminService;

    // get user by email
    @GetMapping("/email/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable("email") String email) {
        return ResponseEntity.ok(adminService.getUserByEmail(email));
    }

    //delete user
    //api/users/{contact}
    @DeleteMapping("/delete/{contact}")
    public String deleteUser(@PathVariable("contact") String contact) {
        return adminService.deleteUser(contact);
    }

    //get user by id
    //api/users/{userId}
    @GetMapping("/userId/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable("userId") String userId) {
        return ResponseEntity.ok(adminService.getUserById(userId));
    }

    @GetMapping("/contact/{contact}")
    public  ResponseEntity<User> getUserByContactNo(@PathVariable("contact") String contact){
        return ResponseEntity.ok(adminService.getUserByContactNo(contact));
    }

    @GetMapping("/deleted/{contact}")
    public ResponseEntity<ApiResponse<DeletedUser>> getDeletedUser(@PathVariable("contact")  String contact){

        return ResponseEntity.ok(ApiResponse.success(deletedUserService.getDeletedUserByContact(contact)));

    }

    @GetMapping("/get-all-deleted-users")
    public ResponseEntity<ApiResponse<PageResponse<DeletedUserResponse>>> getAllDeletedUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "userName"));
        return ResponseEntity.ok(ApiResponse.success("Deleted users", deletedUserService.getAllDeletedUsers(pageable)));
    }

    @GetMapping("/get-all-users")
    public ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "userName"));
        return ResponseEntity.ok(ApiResponse.success("All users", adminService.getAllUsers(pageable)));

    }

    @Transactional
    @PutMapping("/block_user/{contact}")
    public ResponseEntity<ApiResponse<UserBlockOrUnblockResponse>> blockUser(@PathVariable("contact") String contact){
        return ResponseEntity.ok(ApiResponse.success("Blocked User Details",adminService.blockUser(contact)));
    }

    @Transactional
    @PutMapping("/unblock_user/{contact}")
    public ResponseEntity<ApiResponse<UserBlockOrUnblockResponse>> unblockUser(@PathVariable("contact") String contact){
        return ResponseEntity.ok(ApiResponse.success("Unblocked User Details",adminService.unblockUser(contact)));
    }

    @Transactional
    @GetMapping("/get-all-admins")
    public ResponseEntity<ApiResponse<PageResponse<AdminResponseDTO>>> getAdmins(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "adminName"));
        return ResponseEntity.ok(ApiResponse.success("All Admins", adminService.getAllAdmins(pageable)));

    }

    @Transactional
    @DeleteMapping("/delete_admin/{email}")
    public String deleteAdmin(@PathVariable("email") String email){
        return adminService.deleteAdmin(email);
    }

}
