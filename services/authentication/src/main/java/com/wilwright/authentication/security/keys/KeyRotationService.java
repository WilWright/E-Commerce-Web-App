package com.wilwright.authentication.security.keys;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.wilwright.authentication.provider.aws.AwsKeyProvider;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class KeyRotationService {

    private final KeyStore keyStore;
    private final AwsKeyProvider keyProvider;

    @Scheduled(fixedDelay = 3600000)
    public void refreshKeys() {
        KeySnapshot newKeys = keyProvider.getKeySnapshot();
        keyStore.rotate(newKeys);
    }
}
