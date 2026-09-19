package com.e_commerce.ECommerceBackend.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "products", uniqueConstraints = {
        @UniqueConstraint(name = "in_products_sku", columnNames = "sku"),
        @UniqueConstraint(name = "in_products_slug", columnNames = "slug")
},indexes = {
        @Index(name = "idx_product_sku", columnList = "sku", unique = true),
        @Index(name = "idx_product_status", columnList = "status")
})
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE products SET is_deleted = true, is_active = false, status = 'DELETED' WHERE product_id = ? AND version = ?")
@ToString(exclude = {"images"})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="product_id", nullable = false)
    private UUID productId;

    @Column(name = "product_name", nullable = false, length = 250)
    private String name;

    @Column(name = "slug", nullable = false, length = 280)
    private String slug;

    @Column(name = "sku", nullable = false, length = 60)
    private String sku;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "availableSizeNo", nullable = false, length = 60)
    private List<Integer> availableSizeNo = new ArrayList<>();

    @PositiveOrZero
    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @PositiveOrZero
    @Column(name = "discount_price", precision = 12, scale = 2)
    private BigDecimal discountPrice;

    @NotNull
    @Min(0)
    @Column(nullable = false)
    @Builder.Default
    @PositiveOrZero
    private Integer stockQuantity = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ProductStatus status = ProductStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ElementCollection
    @CollectionTable(name = "product_tags", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "tag")
    @Builder.Default
    private Set<String> tags = new HashSet<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductImage> images = new ArrayList<>();

    @Embedded
    private ProductDimensions dimensions; // weight, height, width, length

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = false;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private boolean isDeleted = false;

    @Column(name = "average_rating", precision = 3, scale = 2)
    @Builder.Default
    @DecimalMin("0.00")
    @DecimalMax("5.00")
    private BigDecimal averageRating = BigDecimal.ZERO;

    @PositiveOrZero
    @Column(name = "review_count", nullable = false)
    @Builder.Default
    private Integer reviewCount = 0;

    @Version // optimistic locking
    private Long version;

    // --- domain behavior lives on the model, not just getters/setters ---

    public void updateName(String name) {
        this.name = name;
    }

    public void updateSku(String sku){this.sku=sku;}

    public void updateDescription(String description){
        this.description=description;
    }

    public void updateDiscountPrice(BigDecimal discountPrice){
        this.discountPrice = discountPrice;
    }

    public void updateStockQuantity(Integer stockQuantity){this.stockQuantity=stockQuantity;}

    public void updatePrice(BigDecimal price) {
        this.price = price;
    }

    public void updateProductStatus(ProductStatus status){
        this.status = status;
    }

    public void changeUpdateAt(LocalDateTime updatedAt){
        this.updatedAt=updatedAt;
    }

    public void updateAvailableSizeNo(List<Integer> availableSizeNo){this.availableSizeNo=availableSizeNo;}

    public void updateIsActive(boolean isActive){
        this.isActive=isActive;
    }

    public void updateIsDelete(boolean isDeleted){
        this.isDeleted=isDeleted;
    }

    public void updateReviewCount(Integer reviewCount){
        this.reviewCount=reviewCount;
    }

    public void updateAverageRating(BigDecimal averageRating){
        this.averageRating=averageRating;
    }

    public void updateCategory(Category category){this.category =category;}

    public void updateDimensions(ProductDimensions dimensions){this.dimensions =dimensions;}

    public boolean isInStock() {
        return stockQuantity != null && stockQuantity > 0;
    }

    public BigDecimal getEffectivePrice() {
        return (discountPrice != null && discountPrice.compareTo(BigDecimal.ZERO) > 0) ? discountPrice : price;
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        if (stockQuantity < quantity) throw new IllegalStateException("Insufficient stock for SKU " + sku);
        this.stockQuantity -= quantity;
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        this.stockQuantity += quantity;
    }

    public enum ProductStatus {
        DRAFT, ACTIVE, ARCHIVED, OUT_OF_STOCK, UPDATED, DELETED
    }


}