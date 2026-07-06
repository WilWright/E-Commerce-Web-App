package com.wilwright.authentication.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wilwright.authentication.EnvironmentConfig;
import com.wilwright.authentication.exception.InvalidTokenException;
import com.wilwright.authentication.exception.SessionNotFoundException;
import com.wilwright.authentication.model.AuthToken;
import com.wilwright.authentication.model.AuthToken.Status;
import com.wilwright.authentication.model.Session;
import com.wilwright.authentication.model.User;
import com.wilwright.authentication.repository.SessionRepository;
import com.wilwright.authentication.security.jwt.JwtMapper;
import com.wilwright.authentication.service.UserService.Role;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {

    public record TokenResponse(
        AuthToken authToken,
        String accessToken,
        String refreshToken,
        UUID userId,
        Role userRole
    ) {}

    private final JwtMapper jwtMapper;
    
    private final AuthTokenService authTokenService;
    
    private final SessionRepository sessionRepository;
    
    @Transactional
    public TokenResponse refreshSession(AuthToken authToken, String deviceInfo) {
        if (authToken.isActiveAndCurrent() == false) {
            throw new InvalidTokenException();
        }

        authToken.setStatus(Status.ROTATED);

        Session session = authToken.getSession();
        if (session.getDeviceInfo().equals(deviceInfo) == false) {
            session.setDeviceInfo(deviceInfo);
            // suspicious login email warning
        }

        User user = session.getUser();
        String newAccessToken = jwtMapper.generateTokenFromUser(user);
        String newRefreshToken = authTokenService.getNewToken();
        AuthToken newAuthToken = authTokenService.createAuthToken(newRefreshToken, session);

        return new TokenResponse(
            newAuthToken,
            newAccessToken,
            newRefreshToken,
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

        String accessToken = jwtMapper.generateTokenFromUser(user);
        String refreshToken = authTokenService.getNewToken();
        AuthToken authToken = authTokenService.createAuthToken(refreshToken, session);

        return new TokenResponse(
            authToken,
            accessToken,
            refreshToken,
            user.getId(),
            user.getRole()
        );
    }

    public void revokeSession(AuthToken authToken) {
        if (authToken.isActiveAndCurrent() == false) {
            throw new InvalidTokenException();
        }

        authTokenService.revokeAllBySessionId(authToken.getSession().getId());
    }

    public boolean isRecentAuthentication(AuthToken authToken) {
        if (authToken.isActiveAndCurrent() == false) {
            throw new InvalidTokenException();
        }

        UUID sessionId = authToken.getSession().getId();
        Session session = sessionRepository.findById(sessionId)
            .orElseThrow(() -> new SessionNotFoundException(sessionId.toString()));
            
        Instant validRecentTime = Instant.now().minusSeconds(EnvironmentConfig.getRecentLoginTime());
        return session.getCreatedAt().isAfter(validRecentTime);
    }
}
