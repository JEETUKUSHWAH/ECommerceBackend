package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

/** The user may check out only part of the cart, so the ids are explicit. */
public record FromCartRequest(
        @NotEmpty List<UUID> cartItemIds
) {}
