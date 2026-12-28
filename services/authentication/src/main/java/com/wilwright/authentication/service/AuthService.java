package com.wilwright.authentication.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wilwright.authentication.EnvironmentConfig;
import com.wilwright.authentication.exception.InvalidTokenException;
import com.wilwright.authentication.exception.NotRecentAuthenticationException;
import com.wilwright.authentication.exception.SessionNotFoundException;
import com.wilwright.authentication.exception.InvalidTokenException.InvalidTokenError;
import com.wilwright.authentication.model.AuthToken;
import com.wilwright.authentication.model.AuthToken.Status;
import com.wilwright.authentication.model.AuthToken.RevocationReason;
import com.wilwright.authentication.model.User.Role;
import com.wilwright.authentication.model.Session;
import com.wilwright.authentication.model.User;
import com.wilwright.authentication.repository.SessionRepository;
import com.wilwright.authentication.security.jwt.JwtMapper;
import com.wilwright.authentication.security.jwt.JwtService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {

    public record TokenResponse(
        AuthToken authToken,
        String accessToken,
        Instant accessExpiresAt,
        String refreshToken,
        Instant refreshExpiresAt,
        UUID userId,
        Role userRole
    ) {}

    private final JwtMapper jwtMapper;
    
    private final AuthTokenService authTokenService;
    private final JwtService jwtService;
    
    private final SessionRepository sessionRepository;
    
    @Transactional
    public TokenResponse refreshSession(AuthToken authToken, String deviceInfo) {
        if (authToken.isActiveAndCurrent() == false) {
            throw new InvalidTokenException(InvalidTokenError.TOKEN_EXPIRED, "Token status: " + authToken.getStatus());
        }

        authToken.setStatus(Status.ROTATED);

        Session session = authToken.getSession();
        if (session.getDeviceInfo().equals(deviceInfo) == false) {
            session.setDeviceInfo(deviceInfo);
            sessionRepository.save(session);

            // TODO: suspicious login email warning
        }

        String newAccessToken = jwtMapper.generateTokenFromSession(session);
        String newRefreshToken = authTokenService.getNewToken();
        AuthToken newAuthToken = authTokenService.createAuthToken(newRefreshToken, session);
        
        User user = session.getUser();
        return new TokenResponse(
            newAuthToken,
            newAccessToken,
            jwtService.parseExpiration(newAccessToken).toInstant(),
            newRefreshToken,
            newAuthToken.getExpiresAt(),
            user.getId(),
            user.getRole()
        );
    }

    @Transactional
    public TokenResponse createSession(User user, String deviceInfo) {
        Session session = new Session();
        session.setUser(user);
        session.setDeviceInfo(deviceInfo);
        sessionRepository.save(session);

        String accessToken = jwtMapper.generateTokenFromSession(session);
        String refreshToken = authTokenService.getNewToken();
        AuthToken authToken = authTokenService.createAuthToken(refreshToken, session);

        return new TokenResponse(
            authToken,
            accessToken,
            jwtService.parseExpiration(accessToken).toInstant(),
            refreshToken,
            authToken.getExpiresAt(),
            user.getId(),
            user.getRole()
        );
    }

    public void revokeSession(AuthToken authToken, RevocationReason reason) {
        if (authToken.isActiveAndCurrent() == false) {
            throw new InvalidTokenException(InvalidTokenError.TOKEN_EXPIRED, "Token status: " + authToken.getStatus());
        }

        revokeSession(authToken.getSession().getId(), reason);
    }
    public void revokeSession(UUID sessionId, RevocationReason reason) {
        authTokenService.revokeAllBySessionId(sessionId, reason);
    }

    public void HandleDefaultRecentAuthentication(String authHeader) {
        UUID sessionId = jwtMapper.getSessionIdFromAuthHeader(authHeader, true);

        int secondsThreshold = EnvironmentConfig.getRecentLoginTime();
        if (isRecentAuthentication(sessionId, secondsThreshold, true)) {
            throw new NotRecentAuthenticationException(secondsThreshold);
        }
    }

    public boolean isRecentAuthentication(UUID sessionId, int secondsThreshold, boolean revokeIfNotRecent) {
        Session session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new SessionNotFoundException(sessionId.toString()));
            
        Instant validRecentTime = Instant.now().minusSeconds(secondsThreshold);
        boolean isRecent = session.getCreatedAt().isAfter(validRecentTime);

        if (revokeIfNotRecent && isRecent == false) {
            authTokenService.revokeAllBySessionId(sessionId, RevocationReason.REQUIRED_RECENT_AUTHENTICATION);
        }

        return isRecent;
    }
}
