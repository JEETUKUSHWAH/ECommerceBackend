package com.e_commerce.ECommerceBackend.Service;

import java.math.BigDecimal;

public record PaymentIntent(String id, String clientSecret, BigDecimal amount, String currency) {}
