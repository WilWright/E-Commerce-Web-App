package com.wilwright.authentication.provider.local;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.wilwright.authentication.Logger;
import com.wilwright.authentication.Profiles;
import com.wilwright.authentication.security.keys.KeyProvider;
import com.wilwright.authentication.security.keys.KeySnapshot;

@Profile(Profiles.LOCAL)
@Component
public class LocalKeyProvider implements KeyProvider {
    
    @Override
    public KeySnapshot getKeySnapshot() {
        Path keysPath = Paths.get("local_keys");

        String activeKeyId = null;
        PublicKey publicKey = null;
        PrivateKey signingKey = null;
        String jwks = null;

        try {
            try (Stream<Path> stream = Files.list(keysPath)) {
                stream.forEach(path -> {
                    System.out.println("File: " + path);
                    try {
                        String content = Files.readString(path);
                        System.out.println(content);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        } catch (IOException e) {
            Logger.error(e);
        }

        return new KeySnapshot(activeKeyId, Map.of(activeKeyId, publicKey), signingKey, jwks);
    }
}
