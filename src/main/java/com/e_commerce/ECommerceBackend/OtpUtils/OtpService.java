package com.e_commerce.ECommerceBackend.OtpUtils;

import com.e_commerce.ECommerceBackend.Entity.User;
import com.e_commerce.ECommerceBackend.config.SignupProperties;
import com.e_commerce.ECommerceBackend.config.UpdatesOtpProperties;
import com.e_commerce.ECommerceBackend.dto.redis.*;
import com.e_commerce.ECommerceBackend.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final OtpProperties otpProperties;
    private final SignupProperties signupProperties;
    private final UpdatesOtpProperties updatesOtpProperties;


    /**
     * Creates (or overwrites) a pending signup session in Redis with a freshly
     * generated OTP, and returns the plaintext OTP so the caller can send it via SMS.
     */

    private final ObjectMapper objectMapper;

    private <T> T convert(Object raw, Class<T> type) {
        if (raw == null) {
            return null;
        }
        if (type.isInstance(raw)) {
            return type.cast(raw);
        }
        return objectMapper.convertValue(raw, type);
    }

    public String startPendingSignup(String userName,String phoneNumber, String passwordHash) {

        if (hasPendingSignup(phoneNumber)){
            throw  new AlreadySigningUpException(phoneNumber);
        }

        String otp = OtpGenerator.generate(otpProperties.getLength());
        String otpHash = hashOtp(otp);

        PendingSignup pendingSignup = PendingSignup.builder()
                .userName(userName)
                .phoneNumber(phoneNumber)
                .passwordHash(passwordHash)
                .otpHash(otpHash)
                .attemptsMade(0)
                .otpGeneratedAt(LocalDateTime.now())
                .lastResendAt(LocalDateTime.now())
                .build();

        redisTemplate.opsForValue().set(
                RedisKeyUtil.pendingSignupKey(phoneNumber),
                pendingSignup,
                Duration.ofSeconds(signupProperties.getPendingSessionTtlSeconds())
        );

        return otp;
    }

    /**
     * Regenerates the OTP for an existing pending signup (resend flow), enforcing a cooldown.
     */
    public String resendOtp(String phoneNumber) {
        String key = RedisKeyUtil.pendingSignupKey(phoneNumber);
        PendingSignup pending = convert(redisTemplate.opsForValue().get(key), PendingSignup.class);

        if (pending == null) {
            throw new OtpExpiredOrNotFoundException();
        }

        long secondsSinceLastSend = ChronoUnit.SECONDS.between(pending.getLastResendAt(), LocalDateTime.now());
        if (secondsSinceLastSend < otpProperties.getResendCooldownSeconds()) {
            throw new ResendCooldownException(otpProperties.getResendCooldownSeconds() - secondsSinceLastSend);
        }

        String otp = OtpGenerator.generate(otpProperties.getLength());
        pending.setOtpHash(hashOtp(otp));
        pending.setAttemptsMade(0);
        pending.setOtpGeneratedAt(LocalDateTime.now());
        pending.setLastResendAt(LocalDateTime.now());

        redisTemplate.opsForValue().set(key, pending, Duration.ofSeconds(signupProperties.getPendingSessionTtlSeconds()));

        return otp;
    }

    /**
     * Verifies the submitted OTP against the pending signup stored in Redis.
     * On success, deletes the pending signup and creates a short-lived
     * "verified signup" record keyed by a newly issued verification token.
     *
     * @return the verification token to be used for the /complete-profile step
     */
    public String verifyOtp(String phoneNumber, String submittedOtp) {
        String pendingKey = RedisKeyUtil.pendingSignupKey(phoneNumber);
        PendingSignup pending = convert(redisTemplate.opsForValue().get(pendingKey), PendingSignup.class);

        if (pending == null) {
            throw new OtpExpiredOrNotFoundException();
        }

        if (pending.getAttemptsMade() >= otpProperties.getMaxAttempts()) {
            redisTemplate.delete(pendingKey);
            throw new TooManyAttemptsException();
        }

        boolean matches = BCrypt.checkpw(submittedOtp, pending.getOtpHash());

        if (!matches) {
            pending.setAttemptsMade(pending.getAttemptsMade() + 1);
            // preserve remaining TTL while updating the attempt counter
            Long ttl = redisTemplate.getExpire(pendingKey);
            redisTemplate.opsForValue().set(pendingKey, pending,
                    Duration.ofSeconds(ttl != null && ttl > 0 ? ttl : signupProperties.getPendingSessionTtlSeconds()));
            int attemptsLeft = otpProperties.getMaxAttempts() - pending.getAttemptsMade();
            throw new InvalidOtpException("Incorrect OTP. " + Math.max(attemptsLeft, 0) + " attempt(s) remaining.");
        }

        // OTP correct -> promote to a verified signup session
        redisTemplate.delete(pendingKey);

        String verificationToken = UUID.randomUUID().toString();
        VerifiedSignup verifiedSignup = VerifiedSignup.builder()
                .userName(pending.getUserName())
                .phoneNumber(pending.getPhoneNumber())
                .passwordHash(pending.getPasswordHash())
                .build();

        redisTemplate.opsForValue().set(
                RedisKeyUtil.verifiedSignupKey(verificationToken),
                verifiedSignup,
                Duration.ofSeconds(signupProperties.getVerificationTokenTtlSeconds())
        );

        return verificationToken;
    }

    /** Fetches the verified signup session for the given token, or throws if missing/expired. */
    public VerifiedSignup getVerifiedSignup(String verificationToken) {
        Object value = redisTemplate.opsForValue().get(RedisKeyUtil.verifiedSignupKey(verificationToken));
        VerifiedSignup verifiedSignup = convert(value, VerifiedSignup.class);
        if (verifiedSignup == null) {
            System.out.println("error here");
            throw new InvalidVerificationTokenException();
        }
        return verifiedSignup;
    }

    /** Removes the verified signup session once the profile has been completed. */
    public void clearVerifiedSignup(String verificationToken) {
        redisTemplate.delete(RedisKeyUtil.verifiedSignupKey(verificationToken));
    }

    public boolean hasPendingSignup(String phoneNumber) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(RedisKeyUtil.pendingSignupKey(phoneNumber)));
    }

    public boolean hasPendingPasswordChange(String phoneNumber) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(RedisKeyUtil.pendingPasswordChange(phoneNumber)));
    }

    private String hashOtp(String otp) {
        return BCrypt.hashpw(otp, BCrypt.gensalt(4)); // low cost factor: OTPs are short-lived
    }


    /**
     * for password change.
     */

    public String startPendingPasswordChange(String phoneNumber, UUID userId) {

        if (hasPendingPasswordChange(phoneNumber)){
            throw  new CredUpdateUnderGoException(phoneNumber);
        }


        String otp = OtpGenerator.generate(otpProperties.getLength());
        String otpHash = hashOtp(otp);

        PasswordChangePending passwordChangePending = PasswordChangePending.builder()
                .phoneNumber(phoneNumber)
                .userId(userId)
                .otpHash(otpHash)
                .attemptsMade(0)
                .otpGeneratedAt(LocalDateTime.now())
                .lastResendAt(LocalDateTime.now())
                .build();

        redisTemplate.opsForValue().set(
                RedisKeyUtil.pendingPasswordChange(phoneNumber),
                passwordChangePending,
                Duration.ofSeconds(updatesOtpProperties.getPendingSessionTtlSeconds())
        );

        return otp;
    }

    public String resendPasswordChangeOtp(String phoneNumber) {
        String key = RedisKeyUtil.pendingPasswordChange(phoneNumber);
        PasswordChangePending pending = convert(redisTemplate.opsForValue().get(key), PasswordChangePending.class);

        if (pending == null) {
            throw new OtpExpiredOrNotFoundException();
        }

        long secondsSinceLastSend = ChronoUnit.SECONDS.between(pending.getLastResendAt(), LocalDateTime.now());
        if (secondsSinceLastSend < otpProperties.getResendCooldownSeconds()) {
            throw new ResendCooldownException(otpProperties.getResendCooldownSeconds() - secondsSinceLastSend);
        }

        String otp = OtpGenerator.generate(otpProperties.getLength());
        pending.setOtpHash(hashOtp(otp));
        pending.setAttemptsMade(0);
        pending.setOtpGeneratedAt(LocalDateTime.now());
        pending.setLastResendAt(LocalDateTime.now());

        redisTemplate.opsForValue().set(key, pending, Duration.ofSeconds(updatesOtpProperties   .getPendingSessionTtlSeconds()));

        return otp;
    }

    public String verifyPasswordChangeOtp(String phoneNumber, String submittedOtp) {
        String pendingKey = RedisKeyUtil.pendingPasswordChange(phoneNumber);
        PasswordChangePending pending = convert(redisTemplate.opsForValue().get(pendingKey), PasswordChangePending.class);

        if (pending == null) {
            throw new OtpExpiredOrNotFoundException();
        }

        if (pending.getAttemptsMade() >= otpProperties.getMaxAttempts()) {
            redisTemplate.delete(pendingKey);
            throw new TooManyAttemptsException();
        }

        boolean matches = BCrypt.checkpw(submittedOtp, pending.getOtpHash());

        if (!matches) {
            pending.setAttemptsMade(pending.getAttemptsMade() + 1);
            // preserve remaining TTL while updating the attempt counter
            Long ttl = redisTemplate.getExpire(pendingKey);
            redisTemplate.opsForValue().set(pendingKey, pending,
                    Duration.ofSeconds(ttl != null && ttl > 0 ? ttl : updatesOtpProperties.getPendingSessionTtlSeconds()));
            int attemptsLeft = otpProperties.getMaxAttempts() - pending.getAttemptsMade();
            throw new InvalidOtpException("Incorrect OTP. " + Math.max(attemptsLeft, 0) + " attempt(s) remaining.");
        }

        // OTP correct -> promote to a verified password change session
        redisTemplate.delete(pendingKey);

        String verificationToken = UUID.randomUUID().toString();
        VerifiedPasswordChange verifiedPasswordChange = VerifiedPasswordChange.builder()
                .userId(pending.getUserId())
                .phoneNumber(pending.getPhoneNumber())
                .build();

        redisTemplate.opsForValue().set(
                RedisKeyUtil.verifiedSignupKey(verificationToken),
                verifiedPasswordChange,
                Duration.ofSeconds(updatesOtpProperties.getVerificationTokenTtlSeconds())
        );

        return verificationToken;
    }

    public VerifiedPasswordChange getVerifiedPasswordChange(String verificationToken) {
        Object value = redisTemplate.opsForValue().get(RedisKeyUtil.verifiedSignupKey(verificationToken));
        VerifiedPasswordChange verifiedPasswordChange = convert(value, VerifiedPasswordChange.class);
        if (verifiedPasswordChange == null) {
            System.out.println("error here");
            throw new InvalidVerificationTokenException();
        }
        return verifiedPasswordChange;
    }

    public void clearVerifiedPasswordChange(String verificationToken) {
        redisTemplate.delete(RedisKeyUtil.verifiedPasswordChange(verificationToken));
    }

}
