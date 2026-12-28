package com.wilwright.authentication.security.jwt;

import java.io.IOException;
import java.util.UUID;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.wilwright.authentication.Logger;
import com.wilwright.authentication.security.user.AuthUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Component
@AllArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    @AllArgsConstructor
    public enum Claim {
        SESSION_ID         ("sid"),
        AUTHENTICATION_TIME("auth_time"),
        ROLE               ("role"),
        IS_VERIFIED        ("is_verified");

        @Getter
        private final String key;
    }

    private final JwtService jwtService;
    private final AuthUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) 
            throws ServletException, IOException {
        
        SecurityContext context = SecurityContextHolder.getContext();
        if (context.getAuthentication() == null) {
            String token = jwtService.parseToken(request);
            if (token == null) {
                Logger.debug("Security Context: No token");
            }

            if (jwtService.isTokenValid(token)) {
                Logger.debug("Security Context: Valid token");

                String subject = jwtService.parseSubject(token);
                UserDetails userDetails = userDetailsService.loadById(UUID.fromString(subject));
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
                    
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                context.setAuthentication(authToken);
            }
        } else {
            Logger.debug("Security Context: Already set");
        }

        filterChain.doFilter(request, response);
    }
}
