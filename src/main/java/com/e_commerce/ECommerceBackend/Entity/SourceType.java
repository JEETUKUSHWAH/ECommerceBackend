package com.e_commerce.ECommerceBackend.Entity;

/** How the checkout was started. Both paths end up in the same order pipeline. */
public enum SourceType {
    CART,
    BUY_NOW
}
