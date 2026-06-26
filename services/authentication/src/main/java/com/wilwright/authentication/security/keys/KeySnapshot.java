package com.wilwright.authentication.security.keys;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public final class KeySnapshot {

    private final String activeKid;
    private final Map<String, PublicKey> publicKeys;
    
    @Getter
    private final PrivateKey signingKey;

    @Getter
    private final String jwks;

    public PublicKey getActivePublicKey() {
        return getPublicKey(activeKid);
    }
    public PublicKey getPublicKey(String kid) {
        return publicKeys.get(kid);
    }
}
