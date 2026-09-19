package com.e_commerce.ECommerceBackend.Service;

import com.e_commerce.ECommerceBackend.dto.Requests.CategoryRequest;
import com.e_commerce.ECommerceBackend.dto.response.CategoryResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    @Transactional
    CategoryResponse createCategory(CategoryRequest categoryRequest);


    @Transactional
    CategoryResponse updateCategory(UUID id, CategoryRequest request);

    @Transactional
    String deleteCategory(UUID id);

    @Transactional(readOnly = true)
    CategoryResponse getCategoryById(UUID id);

    @Transactional(readOnly = true)
    CategoryResponse getCategoryBySlug(String slug);

    @Transactional(readOnly = true)
    List<CategoryResponse> getCategoryTree();
}
