package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Repository.UserRepository;
import com.e_commerce.ECommerceBackend.Service.CartService;
import com.e_commerce.ECommerceBackend.config.AppConstants;
import com.e_commerce.ECommerceBackend.dto.Requests.CartItemRequest;
import com.e_commerce.ECommerceBackend.dto.response.ApiResponse;
import com.e_commerce.ECommerceBackend.dto.response.CartItemResponse;
import com.e_commerce.ECommerceBackend.dto.response.CartResponse;
import com.e_commerce.ECommerceBackend.exception.UserNotExistsException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user/cart")
@PreAuthorize("hasRole('"+ AppConstants.CUSTOMER_ROLE +"')")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    @GetMapping("/getcart")
    public ResponseEntity<ApiResponse<CartResponse>> getCart(Authentication authentication){
        User user = userRepository.findByUserContactNo(authentication.getName()).orElseThrow(() -> new UserNotExistsException("User not found."));
        return ResponseEntity.ok(ApiResponse.success("Cart retrieved", cartService.getCart(user.getUserId())));
    }

    @PostMapping("/add-items")
    public ResponseEntity<ApiResponse<CartResponse>> addItems(Authentication authentication, @Valid @RequestBody CartItemRequest request){
        User user = userRepository.findByUserContactNo(authentication.getName()).orElseThrow(() -> new UserNotExistsException("User not found."));
        CartResponse response = cartService.addItem(user.getUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/remove-item/{item_id}")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(Authentication authentication, @PathVariable("item_id") UUID itemId){
        User user = userRepository.findByUserContactNo(authentication.getName()).orElseThrow(()-> new UserNotExistsException("User not found."));
        CartResponse response =  cartService.removeItem(user.getUserId(), itemId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/update-item/{item_id}")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(Authentication authentication, @PathVariable("item_id") UUID itemId, @Valid @RequestBody CartItemRequest request){
        User user = userRepository.findByUserContactNo(authentication.getName()).orElseThrow(()-> new UserNotExistsException("User not found."));
        CartResponse response =  cartService.updateItem(user.getUserId(), itemId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/clear-cart")
    public ResponseEntity<ApiResponse<CartResponse>> clearCart(Authentication authentication){
        User user = userRepository.findByUserContactNo(authentication.getName()).orElseThrow(() -> new UserNotExistsException("User not found."));
        CartResponse response = cartService.clearCart(user.getUserId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

}
