package com.e_commerce.ECommerceBackend.Service.Impl;

import com.e_commerce.ECommerceBackend.Entity.Category;
import com.e_commerce.ECommerceBackend.Entity.Inventory;
import com.e_commerce.ECommerceBackend.Entity.ProductImage;
import com.e_commerce.ECommerceBackend.Entity.Product;
import com.e_commerce.ECommerceBackend.Repository.CategoryRepository;
import com.e_commerce.ECommerceBackend.Repository.InventoryRepository;
import com.e_commerce.ECommerceBackend.Repository.ProductRepository;
import com.e_commerce.ECommerceBackend.Service.ProductService;
import com.e_commerce.ECommerceBackend.dto.Requests.ProductRequest;
import com.e_commerce.ECommerceBackend.dto.response.PageResponse;
import com.e_commerce.ECommerceBackend.dto.response.ProductImageResponse;
import com.e_commerce.ECommerceBackend.dto.response.ProductResponse;
import com.e_commerce.ECommerceBackend.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private  final InventoryRepository inventoryRepository;

    @Transactional
    @Override
    public ProductResponse createProduct(ProductRequest productRequest){

        if (productRepository.existsBySku(productRequest.getSku())){
            throw new DuplicateResourceException("A product with SKU '" + productRequest.getSku() + "' already exists");
        }

        Category category = categoryRepository.findById( productRequest.getCategoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + productRequest.getCategoryId()));

        String slug = generateUniqueSlug(productRequest.getName());

        Product product= Product.builder()
                .name(productRequest.getName())
                .slug(slug)
                .sku(productRequest.getSku())
                .description(productRequest.getDescription())
                .price(productRequest.getPrice())
                .discountPrice(productRequest.getDiscountPrice())
                .stockQuantity(productRequest.getStockQuantity())
                .tags(productRequest.getTags())
                .availableSizeNo(productRequest.getAvailableSizeNo())
                .dimensions(productRequest.getDimensions())
                .category(category).build();

        attachImages(product, productRequest.getImageUrls());
        product = productRepository.save(product);

        Inventory inventory = new Inventory();
        inventory.setProductId(product.getProductId());
        inventory.setAvailable(productRequest.getStockQuantity());
        inventory.setReserved(0);
        inventoryRepository.save(inventory);

        return toResponse(product);

    }

    @Transactional
    @Override
    public ProductResponse updateProduct(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (!product.getSku().equals(request.getSku()) && productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("A product with SKU '" + request.getSku() + "' already exists");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        product.updateName(request.getName());
        product.updateSku(request.getSku());
        product.updateDescription(request.getDescription());
        product.updatePrice(request.getPrice());
        product.updateDiscountPrice(request.getDiscountPrice());
        product.updateStockQuantity(request.getStockQuantity());
        product.updateProductStatus(Product.ProductStatus.UPDATED);
        product.changeUpdateAt(LocalDateTime.now());
        product.updateDimensions(request.getDimensions());
        product.updateAvailableSizeNo(request.getAvailableSizeNo());
        product.updateCategory(category);

        if (request.getImageUrls() != null) {
            product.getImages().clear();
            attachImages(product, request.getImageUrls());
        }

        Inventory inventory= inventoryRepository.findByProductId(product.getProductId()).orElseThrow(() -> new ResourceNotFoundException("Inventory not found for this product."));
        inventory.setAvailable(product.getStockQuantity());
        inventoryRepository.save(inventory);
        product = productRepository.save(product);
        return toResponse(product);
    }

    @Transactional
    @Override
    public String deleteProduct(UUID id){
        Product product = productRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Product not found with id: "+id));
        if (product.isDeleted()){
            return "No Product found with id: "+id;
        }
        Inventory inventory= inventoryRepository.findByProductId(product.getProductId()).orElseThrow(() -> new ResourceNotFoundException("Inventory not found for this product."));
        inventoryRepository.delete(inventory);
        productRepository.delete(product);
        return "Product deleted successfully";
    }

    @Transactional
    @Override
    public PageResponse<ProductResponse> getAllProduct(Pageable pageable){
        Page<Product> page = productRepository.findAll(pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional
    @Override
    public PageResponse<ProductResponse> getAllActiveProducts(Pageable pageable){
        Page<Product> page = productRepository.findByStatus(pageable, Product.ProductStatus.ACTIVE);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional
    @Override
    public PageResponse<ProductResponse> getAllInactiveProducts(Pageable pageable){
        Page<Product> page = productRepository.findByStatus(pageable, Product.ProductStatus.ARCHIVED);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional
    @Override
    public PageResponse<ProductResponse> getAllDeletedProducts(Pageable pageable){
        Page<Product> page = productRepository.findByStatus(pageable, Product.ProductStatus.DELETED);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional
    @Override
    public String activateProduct(UUID id){
        Product product = productRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Product not found with id: "+id));
        if (product.isDeleted()){
            throw new CannotActivateOrDeactivateException("Product can't be activate, product was deleted.");
        }
        if (product.isActive()){
            throw new ProductAlreadyActivatedOrNotException("Product already activated.");
        }
        product.updateIsActive(true);
        product.updateProductStatus(Product.ProductStatus.ACTIVE);
        productRepository.save(product);
        return "Product activated successfully.";
    }

    @Transactional
    @Override
    public String deactivateProduct(UUID id){
        Product product = productRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Product not found with id: "+id));
        if (product.isDeleted()){
            throw new CannotActivateOrDeactivateException("Product can't be deactivate, product was deleted.");
        }
        if(!product.isActive()){
            throw new ProductAlreadyActivatedOrNotException("Product already deactivated.");
        }
        product.updateIsActive(false);
        product.updateProductStatus(Product.ProductStatus.ARCHIVED);
        productRepository.save(product);
        return "Product deactivated successfully";
    }

    @Transactional
    @Override
    public ProductResponse increaseProductStock(UUID productId, Integer value){
        Product product =productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product not found with id: "+productId));
        if (product.isDeleted()) {
            throw new IncreaseOrDecreaseStockException("Stock can't be increase, product was deleted.");
        }
        product.increaseStock(value);
        productRepository.save(product);
        return toResponse(product);
    }

    @Transactional
    @Override
    public ProductResponse decreaseProductStock(UUID productId, Integer value){
        Product product =productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product not found with id: "+productId));
        if (product.isDeleted()) {
            throw new IncreaseOrDecreaseStockException("Stock can't be decrease, product was deleted.");
        }
        product.decreaseStock(value);
        productRepository.save(product);
        return toResponse(product);
    }

    private void attachImages(Product product, List<String> imageUrls) {
        if (imageUrls == null) return;
        int order = 0;
        for (String url : imageUrls) {
            product.getImages().add(ProductImage.builder()
                    .imageUrl(url)
                    .displayOrder(order++)
                    .product(product)
                    .build());
        }
    }

    private String generateUniqueSlug(String name) {
        String base = name.toLowerCase().trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        String candidate = base;
        int suffix = 1;
        while (productRepository.existsBySlug(candidate)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }

    private ProductResponse toResponse(Product product) {
        List<ProductImageResponse> images = product.getImages().stream()
                .map(img -> ProductImageResponse.builder()
                        .id(img.getImageId())
                        .imageUrl(img.getImageUrl())
                        .altText(img.getAltText())
                        .displayOrder(img.getDisplayOrder())
                        .build())
                .collect(Collectors.toList());

        return ProductResponse.builder()
                .productId(product.getProductId())
                .name(product.getName())
                .slug(product.getSlug())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .discountPrice(product.getDiscountPrice())
                .status(product.getStatus())
                .availableSizeNo(product.getAvailableSizeNo())
                .effectivePrice(product.getEffectivePrice())
                .stockQuantity(product.getStockQuantity())
                .inStock(product.isInStock())
                .averageRating(product.getAverageRating())
                .reviewCount(product.getReviewCount())
                .categoryId(product.getCategory().getCategoryId())
                .category(product.getCategory().getName())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .dimensions(product.getDimensions())
                .isActive(product.isActive())
                .isDeleted(product.isDeleted())
                .tags(product.getTags())
                .images(images)
                .build();
    }

}
