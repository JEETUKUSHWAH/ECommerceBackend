package com.e_commerce.ECommerceBackend.config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@ConfigurationProperties(prefix = "app.changes-otp-properties")
@Component
public class UpdatesOtpProperties {

    private long pendingSessionTtlSeconds = 300;
    private long verificationTokenTtlSeconds = 600;

}
