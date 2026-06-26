package com.wilwright.authentication.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wilwright.authentication.EnvironmentConfig;
import com.wilwright.authentication.dto.response.LoginResponse;
import com.wilwright.authentication.dto.response.RefreshResponse;
import com.wilwright.authentication.exception.InvalidRefreshTokenException;
import com.wilwright.authentication.exception.SessionNotFoundException;
import com.wilwright.authentication.model.Session;
import com.wilwright.authentication.model.Token;
import com.wilwright.authentication.model.Token.Status;
import com.wilwright.authentication.repository.SessionRepository;
import com.wilwright.authentication.repository.TokenRepository;
import com.wilwright.authentication.security.jwt.JwtMapper;
import com.wilwright.authentication.security.user.AuthUserDetails;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final JwtMapper jwtMapper;

    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();

    private final UserService userService;

    private final SessionRepository sessionRepository;
    private final TokenRepository tokenRepository;
    
    @Transactional
    public RefreshResponse refresh(String refreshToken, String deviceInfo) throws InvalidRefreshTokenException {
        String tokenHash = passwordEncoder.encode(refreshToken);
        Token token = tokenRepository.findByTokenHash(tokenHash)
            .orElseThrow(() -> new InvalidRefreshTokenException(refreshToken));

        if (token.getExpiresAt().isBefore(Instant.now()) || token.getStatus() != Status.ACTIVE) {
            throw new InvalidRefreshTokenException(refreshToken);
        }

        token.setStatus(Status.ROTATED);

        Session session = token.getSession();
        if (session.getDeviceInfo().equals(deviceInfo) == false) {
            // suspicious login email warning
        }

        String newRefreshToken = getNewRefreshToken();
        Token newToken = createToken(newRefreshToken, session);
        tokenRepository.save(newToken);

        String accessToken = jwtMapper.generateTokenFromUser(session.getUser());
        return new RefreshResponse(accessToken, newRefreshToken);
    }

    @Transactional
    public LoginResponse login(String username, String password, String deviceInfo) {
        AuthUserDetails userDetails = (AuthUserDetails)userService.login(username, password);
        
        Instant now = Instant.now();

        Session session = new Session();
        session.setCreatedAt(now);
        session.setUser(userDetails.getUser());
        session.setDeviceInfo(deviceInfo);
        sessionRepository.save(session);

        String accessToken = jwtMapper.generateTokenFromUser(userDetails.getUser());
        String refreshToken = getNewRefreshToken();

        Token token = createToken(refreshToken, session);
        tokenRepository.save(token);

        return new LoginResponse(accessToken, refreshToken);
    }

    @Transactional
    public void logout(String refreshToken) {
        String tokenHash = passwordEncoder.encode(refreshToken);
        Token token = tokenRepository.findByTokenHash(tokenHash)
            .orElseThrow(() -> new InvalidRefreshTokenException(refreshToken));

        if (token.getExpiresAt().isBefore(Instant.now()) || token.getStatus() != Status.ACTIVE) {
            throw new InvalidRefreshTokenException(refreshToken);
        }

        token.setStatus(Status.REVOKED);
    }

    public void register(String username, String password) {
        userService.register(username, password);
    }

    @Transactional
    public void revokeSession(UUID sessionId) throws SessionNotFoundException {
        List<Token> tokens = tokenRepository.findAllBySessionId(sessionId);

        if (tokens.isEmpty()) {
            throw new SessionNotFoundException(sessionId.toString());
        }

        boolean revoked = false;
        for (Token token : tokens) {
            if (token.getStatus() == Status.ACTIVE) {
                token.setStatus(Status.REVOKED);
                revoked = true;
            }
        }

        if (revoked == false) {
            throw new RuntimeException(String.format("Session %s is not active", sessionId));
        }
    }

    private String getNewRefreshToken() {
        byte[] randomBytes = new byte[32]; // 256-bit token
        secureRandom.nextBytes(randomBytes);
        return encoder.encodeToString(randomBytes);
    }

    private Token createToken(String refreshToken, Session session) {
        String tokenHash = passwordEncoder.encode(refreshToken);

        Instant now = Instant.now();
        Instant expiresAt = getRefreshExpireTime(now);

        Token token = new Token();
        token.setStatus(Status.ACTIVE);
        token.setTokenHash(tokenHash);
        token.setCreatedAt(now);
        token.setExpiresAt(expiresAt);
        token.setSession(session);

        return token;
    }

    private Instant getRefreshExpireTime(Instant from) {
        return from.plus(EnvironmentConfig.getJwtRefreshExpireTime(), ChronoUnit.SECONDS);
    }
}
