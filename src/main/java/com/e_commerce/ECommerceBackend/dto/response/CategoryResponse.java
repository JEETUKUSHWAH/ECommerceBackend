package com.e_commerce.ECommerceBackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    private UUID id;
    private String name;
    private String slug;
    private String description;
    private boolean isActive;
    private boolean isDeleted;
    private String imageUrl;
    private UUID parentId;
    private List<CategoryResponse> children;
}
