package com.wilwright.authentication.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.session.SessionAuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wilwright.authentication.EnvironmentConfig;
import com.wilwright.authentication.Logger;
import com.wilwright.authentication.exception.InvalidTokenException;
import com.wilwright.authentication.exception.SessionNotFoundException;
import com.wilwright.authentication.model.AuthToken;
import com.wilwright.authentication.model.Session;
import com.wilwright.authentication.model.AuthToken.Status;
import com.wilwright.authentication.repository.AuthTokenRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthTokenService {

    private final AuthTokenRepository authTokenRepository;

    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder tokenByteEncoder = Base64.getUrlEncoder().withoutPadding();
    private static final BCryptPasswordEncoder tokenEncoder = new BCryptPasswordEncoder(12);

    public AuthToken findAuthTokenByToken(String token) {
        String tokenHash = tokenEncoder.encode(token);
        return authTokenRepository.findByTokenHash(tokenHash)
            .orElseThrow(() -> new InvalidTokenException());
    }

    @Transactional
    public void revokeAllBySessionId(UUID sessionId) {
        List<AuthToken> authTokens = authTokenRepository.findAllBySessionId(sessionId);

        if (authTokens.isEmpty()) {
            throw new SessionNotFoundException(sessionId.toString());
        }

        boolean revoked = false;
        for (AuthToken authToken : authTokens) {
            if (authToken.getStatus() == Status.ACTIVE) {
                authToken.setStatus(Status.REVOKED);
                revoked = true;
            }
        }

        if (revoked == false) {
            throw new SessionAuthenticationException(String.format("Session %s is not active", sessionId));
        }
    }

    public String getNewToken() {
        byte[] randomBytes = new byte[32]; // 256-bit token
        secureRandom.nextBytes(randomBytes);
        Logger.debug("Refresh Token", tokenByteEncoder.encodeToString(randomBytes));
        return tokenByteEncoder.encodeToString(randomBytes);
    }

    public AuthToken createAuthToken(String token, Session session) {
        String tokenHash = tokenEncoder.encode(token);

        Instant expiresAt = getRefreshTokenExpireTime(Instant.now());

        AuthToken authToken = new AuthToken();
        authToken.setStatus(Status.ACTIVE);
        authToken.setTokenHash(tokenHash);
        authToken.setExpiresAt(expiresAt);
        authToken.setSession(session);
        authTokenRepository.save(authToken);

        return authToken;
    }

    private Instant getRefreshTokenExpireTime(Instant from) {
        return from.plusSeconds(EnvironmentConfig.getRefreshTokenExpireTime());
    }
}
