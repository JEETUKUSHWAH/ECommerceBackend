package com.e_commerce.ECommerceBackend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Checkout checkout,
        OrderProps order,
        Idempotency idempotency
) {
    public record Checkout(@DefaultValue("PT30M") Duration sessionTtl) {}

    public record OrderProps(@DefaultValue("PT15M") Duration paymentWindow) {}

    public record Idempotency(
            @DefaultValue("PT60S") Duration inFlightTimeout,
            @DefaultValue("P3D") Duration retention
    ) {}
}

