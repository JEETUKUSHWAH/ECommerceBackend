package com.e_commerce.ECommerceBackend.OtpUtils;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@ConfigurationProperties(prefix = "app.otp-sender")
@Component
public class OtpSenderProperties {
    /**
     * When true, the generated OTP is logged to the console AND returned in the
     * API response so the flow can be tested without a real SMS gateway.
     * Set to false in production and wire up a real provider (Twilio, MSG91, SNS, etc.)
     */
    private boolean devMode = true;
}
