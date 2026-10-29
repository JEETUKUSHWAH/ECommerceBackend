package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.Service.OrderPlacementService;
import com.e_commerce.ECommerceBackend.Service.OrderQueryService;
import com.e_commerce.ECommerceBackend.Service.UserService;
import com.e_commerce.ECommerceBackend.dto.Requests.UpdateOrderStatusRequest;
import com.e_commerce.ECommerceBackend.dto.response.OrderResponse;
import com.e_commerce.ECommerceBackend.dto.Requests.PlaceOrderRequest;
import com.e_commerce.ECommerceBackend.dto.response.ApiResponse;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import io.netty.util.internal.SuppressJava6Requirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderPlacementService orderPlacementService;
    private final OrderQueryService orderQueryService;
    private final UserService userService;

    /**
     * The Idempotency-Key header is REQUIRED. The client must generate it once,
     * when the checkout screen is opened, and reuse it for every retry of the same
     * intent. Generating a fresh key per button click defeats the entire mechanism —
     * using the checkout sessionId is the simplest correct choice.
     *
     * 201 Created -> the order was placed by this call
     * 200 OK      -> replayed; the order already existed
     */
    @PostMapping("place-order")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderResponse> place(
            Authentication authentication,
            @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 128) String idempotencyKey,
            @Valid @RequestBody PlaceOrderRequest request) {

        User user = userService.getUser(authentication);
        UUID userId = user.getUserId();

        OrderResponse response = orderPlacementService.place(userId, idempotencyKey, request);

        return ResponseEntity
                .status(response.replayed() ? HttpStatus.OK : HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/get-my-order/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse get(Authentication authentication, @PathVariable UUID orderId) {
        User user = userService.getUser(authentication);
        UUID userId = user.getUserId();
        return orderQueryService.get(userId, orderId);
    }

    @GetMapping("/get-my-orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<OrderResponse> list(Authentication authentication) {
        User user = userService.getUser(authentication);
        UUID userId = user.getUserId();
        return orderQueryService.list(userId);
    }

    @GetMapping("/get-order-by-id/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse getOrderById(@PathVariable UUID orderId) {
        return orderQueryService.getOrderById(orderId);
    }


    @GetMapping("/get-all-orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size

    ){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.success("All orders", orderQueryService.getAllOrder(pageable)));
    }

    @GetMapping("/get-all-confirmed-orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getAllConfirmedOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size

    ){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.success("All confirmed orders", orderQueryService.getAllConfirmedOrders(pageable)));
    }

    @GetMapping("/get-all-cancelled-orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getAllCancelledOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size

    ){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.success("All cancelled orders", orderQueryService.getAllCancelledOrders(pageable)));
    }

    @PatchMapping("/cancel-order/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderQueryService.cancelOrder(orderId));
    }

    @PatchMapping("user/cancel-order/{orderId}/{reason}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderResponse> cancelOrderByCustomer(Authentication authentication, @PathVariable UUID orderId, @PathVariable String reason) {
        User user = userService.getUser(authentication);
        UUID userId =user.getUserId();
        return ResponseEntity.ok(orderQueryService.cancelOrderByCustomer(userId,orderId, reason));
    }

    @PatchMapping("update-order-status/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable UUID orderId, @Valid @RequestBody UpdateOrderStatusRequest updateOrderStatusRequest) {

        return  ResponseEntity.ok(orderQueryService.updateOrderStatus(orderId, updateOrderStatusRequest.orderStatus()));

    }

}
