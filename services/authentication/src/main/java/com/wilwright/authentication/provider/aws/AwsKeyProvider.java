package com.wilwright.authentication.provider.aws;

import org.springframework.context.annotation.Profile;

import com.wilwright.authentication.Profiles;
import com.wilwright.authentication.security.keys.KeyProvider;
import com.wilwright.authentication.security.keys.KeySnapshot;

@Profile(Profiles.DEPLOYED)
public class AwsKeyProvider implements KeyProvider {
    @Override
    public KeySnapshot getKeySnapshot() {
        // TODO Auto-generated method stub
        return null;
    }
}
