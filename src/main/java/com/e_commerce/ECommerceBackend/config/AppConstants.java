package com.e_commerce.ECommerceBackend.config;

public class AppConstants {


    public static final String[] PUBLIC_URLS = {
            "/api/auth/**",
            "/api/admin/auth/**",
            "/api/public/products/get-all-active-products",
            "/api/product/review/get-product-reviews/{product_id}"

    };

    public static final String[] AUTH_ADMIN_URLS= {
            "/api/admin/**",
            "/api/public/products/create-product",
            "/api/public/products/update-product/{id}",
            "/api/public/products/delete-product/{id}",
            "/api/public/products/get-all-products",
            "/api/public/products/get-all-inactive-products",
            "/api/public/products/get-all-deleted-products",
            "/api/public/products/activate-product/{id}",
            "/api/public/products/deactivate-product/{id}",
            "/api/public/products/decrease-product/{product_id}",
            "/api/public/products/increase-product/{product_id}"


    };

    public static final String[] AUTH_CUSTOMER_URLS= {
            "/api/users/**",
            "/api/product/review/post-review/{product_id}",
            "/api/product/review//delete-product-review/{review_id}",
            "/api/user/cart/**",
            "/api/checkout/**",
            "/api/buy-now/**"
    };

    public static final String ADMIN_ROLE = "ADMIN";
    public static final String CUSTOMER_ROLE = "CUSTOMER";

//    other project-related constants


}
