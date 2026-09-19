package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Service.CategoryService;
import com.e_commerce.ECommerceBackend.config.AppConstants;
import com.e_commerce.ECommerceBackend.dto.Requests.CategoryRequest;
import com.e_commerce.ECommerceBackend.dto.response.ApiResponse;
import com.e_commerce.ECommerceBackend.dto.response.CategoryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/category")
@RequiredArgsConstructor
@PreAuthorize("hasRole('"+ AppConstants.ADMIN_ROLE +"')")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping("/create-category")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest categoryRequest){
        CategoryResponse response = categoryService.createCategory(categoryRequest);
        return ResponseEntity.ok(ApiResponse.success("Category created successfully", response));
    }

    @PatchMapping("/update-category/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(@PathVariable("id") UUID id, @Valid @RequestBody CategoryRequest request){
        CategoryResponse response = categoryService.updateCategory(id, request);
        return ResponseEntity.ok((ApiResponse.success("Category updated successfully", response)));
    }

    @DeleteMapping("/delete-category/{id}")
    public ResponseEntity<ApiResponse<String>> deleteCategory(@PathVariable("id") UUID id){
        String response = categoryService.deleteCategory(id);
        if (!response.equals("Category deleted successfully.")){
            return ResponseEntity.ok(ApiResponse.failure(response));
        }
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/get-category/{id}")
    public  ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(@PathVariable("id") UUID id){
        CategoryResponse response = categoryService.getCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/get-category-by-slug/{slug}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryBySlug(@PathVariable("slug") String slug){
        CategoryResponse response = categoryService.getCategoryBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/get-category-tree")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategoryTree(){
        List<CategoryResponse> responses = categoryService.getCategoryTree();
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

}
