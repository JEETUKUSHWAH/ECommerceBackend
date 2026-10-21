package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record BuyNowRequest(
        @NotNull UUID productId,
        @Min(1) int quantity
) {}
