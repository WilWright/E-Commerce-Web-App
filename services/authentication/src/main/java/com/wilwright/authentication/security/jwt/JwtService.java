package com.wilwright.authentication.security.jwt;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import com.wilwright.authentication.EnvironmentConfig;
import com.wilwright.authentication.Logger;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class JwtService {

    private final static String AUTH_HEADER = "Authorization";
    private final static String BEARER_PREFIX = "Bearer ";

    public String generateToken(String subject, Map<String, Object> claims) {
                
        Instant currentDate = Instant.now();
        Instant expireDate = currentDate.plusSeconds(EnvironmentConfig.getJwtExpireTime());

        String jwt = Jwts.builder()
            .id(UUID.randomUUID().toString())
            .subject(subject)
            .claims().add(claims)
            .issuer(EnvironmentConfig.getJwtIssuer())
            .issuedAt(Date.from(currentDate))
            .expiration(Date.from(expireDate))
            .and()
            .signWith(getKey())
            .compact();

        if (EnvironmentConfig.isDev) {
            String parsedJwt = parseClaims(jwt).entrySet()
                .stream()
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining("\n"));
            
            Logger.debug("Generate JWT", parsedJwt + "\n\n" + jwt);
        }

        return jwt;
    }

    public boolean isTokenValid(String token) {
        if (token == null) {
            return false;
        }

        try {
            return isTokenExpired(token) == false;
        } catch (ExpiredJwtException e) {
            return false;
        } catch (JwtException e) {
            Logger.warn("Invalid token: " + e.getMessage(), token);
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        return parseExpiration(token).before(new Date());
    }

    public String parseToken(HttpServletRequest request) {
        String authHeader = request.getHeader(AUTH_HEADER);
        return parseToken(authHeader);
    }
    public String parseToken(String header) {
        if (header == null || header.startsWith(BEARER_PREFIX) == false) {
            return null;
        }
        
        return header.substring(BEARER_PREFIX.length());
    }

    public String parseSubject(String token) {
        if (token == null) {
            return null;
        }

        return parseClaims(token).getSubject();
    }

    public Date parseExpiration(String token) {
        if (token == null) {
            return null;
        }

        return parseClaims(token).getExpiration();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
            .verifyWith(getKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(EnvironmentConfig.getJwtSecretKey());
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
