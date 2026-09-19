package com.e_commerce.ECommerceBackend.Entity;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.math.BigDecimal;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDimensions {
    private BigDecimal weightKg;
    private BigDecimal heightCm;
    private BigDecimal widthCm;
    private BigDecimal lengthCm;
}
