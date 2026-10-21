package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Service.CheckoutSessionService;
import com.e_commerce.ECommerceBackend.Service.UserService;
import com.e_commerce.ECommerceBackend.config.AppConstants;
import com.e_commerce.ECommerceBackend.dto.Requests.BuyNowRequest;
import com.e_commerce.ECommerceBackend.dto.response.CheckoutSessionResponse;
import com.e_commerce.ECommerceBackend.dto.Requests.FromCartRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Two entry points, one output type. Everything after this is shared.
 * The returned sessionId is also the natural idempotency key for POST /api/orders.
 */
@RestController
@RequestMapping("/api/checkout/sessions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('"+ AppConstants.CUSTOMER_ROLE +"')")
public class CheckoutController {

    private final CheckoutSessionService checkoutSessionService;
    private final UserService userService;

    @PostMapping("/buy-now")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutSessionResponse buyNow(Authentication authentication,
                                          @Valid @RequestBody BuyNowRequest request) {

        User user = userService.getUser(authentication);
        UUID userId = user.getUserId();

        return CheckoutSessionResponse.from(
                checkoutSessionService.buyNow(userId, request.productId(), request.quantity()));
    }

    @PostMapping("/from-cart")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutSessionResponse fromCart(Authentication authentication,
                                            @Valid @RequestBody FromCartRequest request) {
        User user = userService.getUser(authentication);
        UUID userId = user.getUserId();
        return CheckoutSessionResponse.from(
                checkoutSessionService.fromCart(userId, request.cartItemIds()));
    }
}
