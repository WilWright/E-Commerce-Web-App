package com.wilwright.authentication.utils;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class PemUtils {

    private final static String ALGORITHM = "RSA";

    public static PrivateKey parsePrivateKey(String pem) {
        try {
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decode(pem));
            return KeyFactory.getInstance(ALGORITHM).generatePrivate(spec);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static PublicKey parsePublicKey(String pem) {
        try {
            X509EncodedKeySpec spec = new X509EncodedKeySpec(decode(pem));
            return KeyFactory.getInstance(ALGORITHM).generatePublic(spec);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static byte[] decode(String pem) {
        String key = pem.split("-----")[1];
        return Base64.getDecoder().decode(key);
    }
}
