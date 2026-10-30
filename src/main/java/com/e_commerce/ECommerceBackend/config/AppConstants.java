package com.e_commerce.ECommerceBackend.config;

public class AppConstants {


    public static final String[] PUBLIC_URLS = {
            "/api/auth/**",
            "/api/admin/auth/**",
            "/api/public/products/get-all-active-products",
            "/api/product/review/get-product-reviews/{product_id}",
            "/api/webhooks/payments/**"
    };

    public static final String[] AUTH_ADMIN_URLS= {
            "/api/admin/**",
            "/api/orders/get-order-by-id/{orderId}",
            "/api/public/products/create-product",
            "/api/public/products/update-product/{id}",
            "/api/public/products/delete-product/{id}",
            "/api/public/products/get-all-products",
            "/api/public/products/get-all-inactive-products",
            "/api/public/products/get-all-deleted-products",
            "/api/public/products/activate-product/{id}",
            "/api/public/products/deactivate-product/{id}",
            "/api/public/products/decrease-product/{product_id}",
            "/api/public/products/increase-product/{product_id}",
            "/api/orders/get-all-confirmed-orders",
            "/api/orders/get-all-cancelled-orders",
            "/api/orders/get-all-orders",
            "/api/orders//get-order-by-id/{orderId}",
            "/api/orders/cancel-order/{orderId}",
            "/api/orders/update-order-status/{orderId}",
            "/api/query/get-all-queries"


    };

    public static final String[] AUTH_CUSTOMER_URLS= {
            "/api/users/**",
            "/api/product/review/post-review/{product_id}",
            "/api/product/review//delete-product-review/{review_id}",
            "/api/user/cart/**",
            "/api/checkout/**",
            "/api/buy-now/**",
            "/api/orders/place-order",
            "/api/orders/get-my-order/{orderId}",
            "/api/orders/get-my-orders",
            "/api/checkout/sessions/**",
            "/api/orders/user/cancel-order/{orderId}/{reason}",
            "/api/query/ask-query"
    };

    public static final String ADMIN_ROLE = "ADMIN";
    public static final String CUSTOMER_ROLE = "CUSTOMER";

//    other project-related constants


}
