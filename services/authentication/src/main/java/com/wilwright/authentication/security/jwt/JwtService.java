package com.wilwright.authentication.security.jwt;

import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import com.wilwright.authentication.EnvironmentConfig;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class JwtService {

    private final static String AUTH_HEADER = "Authorization";
    private final static String BEARER_PREFIX = "Bearer ";

    public String generateToken(String subject, Map<String, Object> claims) {
        Date currentDate = new Date();
        Date expireDate = new Date(currentDate.getTime() + EnvironmentConfig.getJwtAccessExpireTime());

        return Jwts.builder()
            .subject(subject)
            .claims().add(claims)
            .issuer(EnvironmentConfig.getJwtIssuer())
            .issuedAt(currentDate)
            .expiration(expireDate)
            .and()
            .signWith(getKey())
            .compact();
    }

    public boolean isTokenValid(String token) {
        return isTokenExpired(token) == false;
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
        return parseClaims(token).getSubject();
    }

    private Date parseExpiration(String token) {
        return parseClaims(token).getExpiration();
    }

    private Claims parseClaims(String token) {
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
