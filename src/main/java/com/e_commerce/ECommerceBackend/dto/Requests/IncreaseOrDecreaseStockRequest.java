package com.e_commerce.ECommerceBackend.dto.Requests;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncreaseOrDecreaseStockRequest {

    @NotNull(message = "value is required")
    private Integer value;

}
