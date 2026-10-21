package com.e_commerce.ECommerceBackend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * The shared secret used to verify a payment gateway's HMAC signature.
 * In production this is issued BY the gateway when you register the webhook
 * endpoint (e.g. Stripe's "signing secret") — never invented by you.
 */
@ConfigurationProperties(prefix = "app.webhook")
public record WebhookProperties(String signingSecret) {}
