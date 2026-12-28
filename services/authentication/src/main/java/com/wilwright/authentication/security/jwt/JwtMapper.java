package com.wilwright.authentication.security.jwt;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.wilwright.authentication.exception.SessionNotFoundException;
import com.wilwright.authentication.model.Session;
import com.wilwright.authentication.model.User;
import com.wilwright.authentication.security.jwt.JwtFilter.Claim;

import io.jsonwebtoken.Claims;
import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class JwtMapper {
    
    private final JwtService jwtService;

    public String generateTokenFromSession(Session session) {
        User user = session.getUser();

        Map<String, Object> claims = new HashMap<>();
        claims.put(Claim.SESSION_ID         .getKey(), session.getId().toString());
        claims.put(Claim.AUTHENTICATION_TIME.getKey(), session.getCreatedAt().getEpochSecond());
        claims.put(Claim.ROLE               .getKey(), user.getRole().toString());
        claims.put(Claim.IS_VERIFIED        .getKey(), user.isVerified());

        return jwtService.generateToken(user.getId().toString(), claims);
    }

    public UUID getSessionIdFromAuthHeader(String authHeader, boolean errorIfUnauthenticated) {
        String jwt = jwtService.parseToken(authHeader);
        if (jwt != null) {
            Claims claims = jwtService.parseClaims(jwt);
            if (claims != null) {
                Object sessionIdClaim = claims.get(Claim.SESSION_ID.getKey());
                if (sessionIdClaim != null) {
                    return UUID.fromString((String)sessionIdClaim);
                }
            }
        }

        if (errorIfUnauthenticated) {
            throw new SessionNotFoundException("Unauthenticated");
        }

        return null;
    }
}
