package com.e_commerce.ECommerceBackend.Controller;

import com.e_commerce.ECommerceBackend.Service.ProductService;
import com.e_commerce.ECommerceBackend.dto.Requests.IncreaseOrDecreaseStockRequest;
import com.e_commerce.ECommerceBackend.dto.Requests.ProductRequest;
import com.e_commerce.ECommerceBackend.dto.response.ApiResponse;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.dto.response.ProductResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/public/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    @PostMapping("/create-product")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest productRequest){
        ProductResponse response = productService.createProduct(productRequest);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/update-product/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(@PathVariable("id") UUID id, @Valid @RequestBody ProductRequest productRequest){
        ProductResponse response = productService.updateProduct(id, productRequest);
            return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/delete-product/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteProduct(@PathVariable("id") UUID id){
        String response = productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/get-all-products")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "name"));
        return ResponseEntity.ok(ApiResponse.success("All products", productService.getAllProduct(pageable)));
    }

    @GetMapping("/get-all-active-products")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getAllActiveProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "name"));
        return ResponseEntity.ok(ApiResponse.success("All active products", productService.getAllActiveProducts(pageable)));
    }

    @GetMapping("/get-all-inactive-products")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getAllInActiveProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "name"));
        return ResponseEntity.ok(ApiResponse.success("All inactive products", productService.getAllInactiveProducts(pageable)));
    }

    @GetMapping("/get-all-deleted-products")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getAllDeletedProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "name"));
        return ResponseEntity.ok(ApiResponse.success("All deleted products", productService.getAllDeletedProducts(pageable)));
    }

    @PatchMapping("/activate-product/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> activateProduct(@PathVariable("id") UUID id){
        String response = productService.activateProduct(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/deactivate-product/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deactivateProduct(@PathVariable("id") UUID id){
        String response = productService.deactivateProduct(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/increase-product/{product_id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> increaseProduct(@PathVariable("product_id") UUID productId, @Valid @RequestBody IncreaseOrDecreaseStockRequest request){
        ProductResponse response = productService.increaseProductStock(productId, request.getValue());
        return  ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/decrease-product/{product_id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> decreaseProduct(@PathVariable("product_id") UUID productId, @Valid @RequestBody IncreaseOrDecreaseStockRequest request){
        ProductResponse response = productService.decreaseProductStock(productId, request.getValue());
        return  ResponseEntity.ok(ApiResponse.success(response));
    }

}
