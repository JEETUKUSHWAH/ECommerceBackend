package com.e_commerce.ECommerceBackend.exception;

import com.e_commerce.ECommerceBackend.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Object>> handleApiException(ApiException ex) {
        return ResponseEntity.status(ex.getStatus())
                .body(ApiResponse.failure(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.put(error.getField(), error.getDefaultMessage())
        );
        ApiResponse<Object> response = ApiResponse.builder()
                .success(false)
                .message("Validation failed")
                .data(fieldErrors)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler({
            UsernameNotFoundException.class,
            BadCredentialsException.class,
            DisabledException.class,
            CredentialsExpiredException.class
    }
    )
    public ResponseEntity<ApiError> handleAuthException(Exception e, HttpServletRequest request) {
        log.info("Exception: {}", e.getClass().getName());
        var apiError = ApiError.of(HttpStatus.BAD_REQUEST.value(), "Bad Request", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {
        log.error("Unhandled exception", ex);
        if (ex.getCause() != null) {
            log.error("Root cause", ex.getCause());
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.failure("An unexpected error occurred: " + ex.getMessage()));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ProductNotFoundException e, HttpServletRequest request) {
        var apiError = ApiError.of(HttpStatus.BAD_REQUEST.value(), "PRODUCT_NOT_FOUND", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiError> handleInsufficientStock(InsufficientStockException e, HttpServletRequest request) {
        var apiError = ApiError.of(HttpStatus.CONFLICT.value(), "INSUFFICIENT_STOCK", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(EmptyCartException.class)
    public ResponseEntity<ApiError> handleEmptyCart(EmptyCartException e, HttpServletRequest request) {
        var apiError = ApiError.of(HttpStatus.BAD_REQUEST.value(), "EMPTY_CART", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException e, HttpServletRequest request) {
        var apiError = ApiError.of(HttpStatus.NOT_FOUND.value(), "NOT_FOUND", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(SessionNotUsableException.class)
    public ResponseEntity<ApiError> sessionGone(SessionNotUsableException e, HttpServletRequest request) {
        var apiError = ApiError.of(HttpStatus.GONE.value(), "CHECKOUT_SESSION_UNUSABLE", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(SessionAlreadyOrderedException.class)
    public ResponseEntity<ApiError> alreadyOrdered(SessionAlreadyOrderedException e, HttpServletRequest request) {
        var apiError = ApiError.of(HttpStatus.CONFLICT.value(), "ORDER_ALREADY_PLACED", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(OutOfStockException.class)
    public ResponseEntity<ApiError> outOfStock(OutOfStockException e, HttpServletRequest request) {
        var apiError = ApiError.of(HttpStatus.CONFLICT.value(), "OUT_OF_STOCK", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);
    }

    /** Tell the client to come back rather than letting it fire a second order. */
    @ExceptionHandler(RequestInProgressException.class)
    public ResponseEntity<ApiError> inProgress(RequestInProgressException e, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .header(HttpHeaders.RETRY_AFTER, "2")
                .body(ApiError.of(HttpStatus.CONFLICT.value(), "OUT_OF_STOCK", e.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(IdempotencyKeyReuseException.class)
    public ResponseEntity<ApiError> keyReuse(IdempotencyKeyReuseException e, HttpServletRequest request) {
        var apiError = ApiError.of(HttpStatus.UNPROCESSABLE_CONTENT.value(), "IDEMPOTENCY_KEY_REUSED", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(IllegalOrderTransitionException.class)
    public ResponseEntity<ApiError> badTransition(IllegalOrderTransitionException e, HttpServletRequest request) {
        var apiError = ApiError.of(HttpStatus.CONFLICT.value(), "ILLEGAL_ORDER_STATE", e.getMessage(), request.getRequestURI());
        return ResponseEntity.badRequest().body(apiError);
    }

}
