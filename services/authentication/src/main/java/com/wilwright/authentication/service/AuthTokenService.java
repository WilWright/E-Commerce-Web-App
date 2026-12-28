package com.wilwright.authentication.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.wilwright.authentication.EnvironmentConfig;
import com.wilwright.authentication.exception.InvalidTokenException;
import com.wilwright.authentication.exception.SessionNotFoundException;
import com.wilwright.authentication.exception.InvalidTokenException.InvalidTokenError;
import com.wilwright.authentication.model.AuthToken;
import com.wilwright.authentication.model.Session;
import com.wilwright.authentication.model.AuthToken.Status;
import com.wilwright.authentication.model.AuthToken.RevocationReason;
import com.wilwright.authentication.repository.AuthTokenRepository;
import com.wilwright.authentication.utils.HashUtils;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthTokenService {

    private final AuthTokenRepository authTokenRepository;

    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder tokenByteEncoder = Base64.getUrlEncoder().withoutPadding();

    public AuthToken findAuthTokenByToken(String token) {
        String tokenHash = HashUtils.hash(token);
        return authTokenRepository.findByTokenHash(tokenHash)
            .orElseThrow(() -> new InvalidTokenException(InvalidTokenError.TOKEN_INVALID, "Not found"));
    }

    public void revokeAllBySessionId(UUID sessionId, RevocationReason reason) {
        List<AuthToken> authTokens = authTokenRepository.findAllBySessionId(sessionId);

        if (authTokens.isEmpty()) {
            throw new SessionNotFoundException(sessionId.toString());
        }

        for (AuthToken authToken : authTokens) {
            if (authToken.getStatus() == Status.ACTIVE) {
                authToken.setStatus(Status.REVOKED);
                authToken.setRevocationReason(reason);
                authTokenRepository.save(authToken);
            }
        }
    }

    public String getNewToken() {
        byte[] randomBytes = new byte[32]; // 256-bit token
        secureRandom.nextBytes(randomBytes);
        return tokenByteEncoder.encodeToString(randomBytes);
    }

    public AuthToken createAuthToken(String token, Session session) {
        String tokenHash = HashUtils.hash(token);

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
