package com.e_commerce.ECommerceBackend.OtpUtils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Default OtpSender used for local development / testing.
 * Simply logs the OTP instead of sending a real SMS.
 *
 * To go live, implement OtpSender with your provider of choice (e.g. TwilioOtpSender)
 * and mark this bean @ConditionalOnProperty or simply remove it.
 */
@Slf4j
@Service
public class DefaultOtpSender implements OtpSender {

    @Override
    public void send(String cred, String otp) {
        log.info("[SMS-SIMULATION] Sending OTP '{}' to '{}'", otp, cred);
    }
}
