package com.wilwright.authentication.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class HashUtils {

    private static SecretKeySpec secretKeySpec;

    private static final String ALGORITHM = "HmacSHA256";

    public static void SetSecretKey(String secretKey) {
        secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    }

    public static String hash(String s) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(secretKeySpec);

            byte[] hash = mac.doFinal(s.getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Failed hash", e);
        }
    }
}
