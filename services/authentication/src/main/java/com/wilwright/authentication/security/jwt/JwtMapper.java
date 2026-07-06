package com.wilwright.authentication.security.jwt;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.wilwright.authentication.model.User;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class JwtMapper {
    
    private final JwtService jwtService;

    public String generateTokenFromUser(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().toString());

        return jwtService.generateToken(user.getId().toString(), claims);
    }
}
