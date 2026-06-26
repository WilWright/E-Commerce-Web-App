package com.wilwright.authentication.security.keys;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Component
@AllArgsConstructor
public class KeyStore {
    
    @Getter
    private volatile KeySnapshot current;

    public void rotate(KeySnapshot newSnapshot) {
        this.current = newSnapshot;
    }
}
