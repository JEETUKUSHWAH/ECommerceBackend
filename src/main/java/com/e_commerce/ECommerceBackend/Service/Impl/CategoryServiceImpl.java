package com.e_commerce.ECommerceBackend.Service.Impl;

import com.e_commerce.ECommerceBackend.Entity.Category;
import com.e_commerce.ECommerceBackend.Repository.CategoryRepository;
import com.e_commerce.ECommerceBackend.Service.CategoryService;
import com.e_commerce.ECommerceBackend.dto.Requests.CategoryRequest;
import com.e_commerce.ECommerceBackend.dto.response.CategoryResponse;
import com.e_commerce.ECommerceBackend.exception.DuplicateResourceException;
import com.e_commerce.ECommerceBackend.exception.OperationFailedException;
import com.e_commerce.ECommerceBackend.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    @Override
    public CategoryResponse createCategory(CategoryRequest categoryRequest){

        String slug = generateSlug(categoryRequest.getName());

        if (categoryRepository.existsBySlug(slug)) {
            throw new DuplicateResourceException("A category with a similar name already exists");
        }

        Category parent = null;
        if (categoryRequest.getParentId() != null) {
            parent = categoryRepository.findById(categoryRequest.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found with id: " + categoryRequest.getParentId()));
        }

        Category category = Category.builder()
                .name(categoryRequest.getName())
                .slug(slug)
                .description(categoryRequest.getDescription())
                .parent(parent)
                .build();


        category =categoryRepository.save(category);
        return toResponse(category);

    }

    @Transactional
    @Override
    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        if (request.getParentId() != null && !request.getParentId().equals(id)) {
            Category parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found with id: " + request.getParentId()));
            category.setParent(parent);
        }

        category = categoryRepository.save(category);
        return toResponse(category);
    }

    @Transactional
    @Override
    public String deleteCategory(UUID id){
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " +id ));
        List<Category> categories = categoryRepository.findByParentCategoryIdAndIsActiveTrue(category.getCategoryId());
        if (!categories.isEmpty()){
            throw new OperationFailedException("can't delete the category, it is a parent category of another category.");
        }
        category.setActive(false);
        categoryRepository.delete(category);
        return "Category deleted successfully.";
    }

    @Transactional(readOnly = true)
    @Override
    public CategoryResponse getCategoryById(UUID id){
        Category category =categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " +id ));
        return toResponse(category);
    }

    @Transactional(readOnly = true)
    @Override
    public CategoryResponse getCategoryBySlug(String slug){
        Category category = categoryRepository.findBySlug(slug).orElseThrow(() -> new ResourceNotFoundException("Category not found with slug: " +slug ));
        return toResponse(category);
    }

    @Transactional(readOnly = true)
    @Override
    public List<CategoryResponse> getCategoryTree() {
        return categoryRepository.findByParentIsNullAndIsActiveTrue().stream()
                .map(this::toResponseWithChildren)
                .collect(Collectors.toList());
    }

    private CategoryResponse toResponseWithChildren(Category category) {
        List<CategoryResponse> children = categoryRepository.findByParentCategoryIdAndIsActiveTrue(category.getCategoryId()).stream()
                .map(this::toResponseWithChildren)
                .collect(Collectors.toList());

        CategoryResponse response = toResponse(category);
        response.setChildren(children);
        return response;
    }

    private CategoryResponse toResponse(Category category) {

        return CategoryResponse.builder()
                .id(category.getCategoryId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .isActive(category.isActive())
                .isDeleted(category.isDeleted())
                .parentId(category.getParent() != null ? category.getParent().getCategoryId() : null)
                .build();
    }

    private String generateSlug(String name) {
        return name.toLowerCase().trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }

}
