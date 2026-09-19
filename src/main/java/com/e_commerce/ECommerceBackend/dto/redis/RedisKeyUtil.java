package com.e_commerce.ECommerceBackend.dto.redis;

public final class RedisKeyUtil {

    private RedisKeyUtil() {}

    public static String pendingSignupKey(String phoneNumber) {
        return "signup:pending:" + phoneNumber;
    }

    public static String verifiedSignupKey(String verificationToken) {
        return "signup:verified:" + verificationToken;
    }

    public static String pendingPasswordChange(String phoneNumber) {
        return "passwordChange:pending:" + phoneNumber;
    }

    public static String verifiedPasswordChange(String verificationToken) {
        return "passwordChange:verified:" + verificationToken;
    }


}
