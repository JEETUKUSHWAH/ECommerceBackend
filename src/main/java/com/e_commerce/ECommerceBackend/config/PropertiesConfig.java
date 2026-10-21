package com.e_commerce.ECommerceBackend.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({AppProperties.class, WebhookProperties.class})
public class PropertiesConfig {
}

