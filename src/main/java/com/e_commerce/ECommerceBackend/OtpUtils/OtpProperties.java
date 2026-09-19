package com.e_commerce.ECommerceBackend.OtpUtils;

import lombok.Data;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@ConfigurationProperties(prefix = "app.otp")
@Component
public class OtpProperties {
    private int length = 8;
    private long ttlSeconds = 20;
    private int maxAttempts = 5;
    private long resendCooldownSeconds = 30;
}
