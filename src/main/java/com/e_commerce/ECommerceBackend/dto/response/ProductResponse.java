package com.e_commerce.ECommerceBackend.dto.response;

import com.e_commerce.ECommerceBackend.Entity.ProductDimensions;
import com.e_commerce.ECommerceBackend.Entity.Product;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ProductResponse{

    private UUID productId;
    private String name;
    private String slug;
    private String sku;
    private String description;
    private List<Integer> availableSizeNo;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private BigDecimal effectivePrice;
    private Integer stockQuantity;
    private Product.ProductStatus status;
    private boolean inStock;
    private String category;
    private  UUID categoryId;
    private Set<String> tags ;
    private List<ProductImageResponse> images;
    private ProductDimensions dimensions; // weight, height, width, length
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isActive;
    private boolean isDeleted ;
    private BigDecimal averageRating ;
    private Integer reviewCount;

}
