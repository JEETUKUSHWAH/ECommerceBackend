package com.e_commerce.ECommerceBackend.dto.Requests;

import com.e_commerce.ECommerceBackend.Entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(

        @NotNull OrderStatus orderStatus

        ) {
}
