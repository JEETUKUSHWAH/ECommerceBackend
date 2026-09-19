package com.e_commerce.ECommerceBackend.Service;


import com.e_commerce.ECommerceBackend.dto.Requests.ProductRequest;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.dto.response.ProductResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface ProductService {


    @Transactional
    ProductResponse createProduct(ProductRequest productRequest);

    @Transactional
    ProductResponse updateProduct(UUID id, ProductRequest request);

    @Transactional
    String deleteProduct(UUID id);

    @Transactional
    PageResponse<ProductResponse> getAllProduct(Pageable pageable);

    @Transactional
    PageResponse<ProductResponse> getAllActiveProducts(Pageable pageable);

    @Transactional
    PageResponse<ProductResponse> getAllInactiveProducts(Pageable pageable);

    @Transactional
    PageResponse<ProductResponse> getAllDeletedProducts(Pageable pageable);

    @Transactional
    String activateProduct(UUID id);

    @Transactional
    String deactivateProduct(UUID id);

    @Transactional
    ProductResponse increaseProductStock(UUID productId, Integer value);

    @Transactional
    ProductResponse decreaseProductStock(UUID productId, Integer value);
}


