package com.wilwright.authentication.security.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.wilwright.authentication.http.Cookies;
import com.wilwright.authentication.http.Routes;
import com.wilwright.authentication.model.AuthToken;
import com.wilwright.authentication.security.AuthEntryPoint;
import com.wilwright.authentication.security.jwt.JwtFilter;
import com.wilwright.authentication.security.user.AuthUserDetails;
import com.wilwright.authentication.service.AuthService;
import com.wilwright.authentication.service.AuthTokenService;
import com.wilwright.authentication.service.UserService.Role;

import jakarta.servlet.http.Cookie;
import lombok.AllArgsConstructor;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final AuthEntryPoint authEntryPoint;

    private final JwtFilter jwtFilter;

    private final AuthService authService;
    private final AuthTokenService authTokenService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
            .exceptionHandling(e -> e.authenticationEntryPoint(authEntryPoint))
            .authorizeHttpRequests(request -> request
                .requestMatchers(
                    Routes.LOGIN,
                    Routes.REGISTER
                ).permitAll()
                .requestMatchers(Routes.Auth.ADMIN).access(isSecureRole(Role.ADMIN))
                .requestMatchers(Routes.Auth.OWNER).access(isSecureRole(Role.OWNER))
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @SafeVarargs
    private AuthorizationManager<RequestAuthorizationContext> satisfyAll(AuthorizationManager<RequestAuthorizationContext>... conditions) {
        return (authentication, context) -> {
            for (AuthorizationManager<RequestAuthorizationContext> condition : conditions) {
                if (condition.authorize(authentication, context).isGranted() == false) {
                    return new AuthorizationDecision(false);
                }
            }
            return new AuthorizationDecision(true);
        };
    }

    private AuthorizationManager<RequestAuthorizationContext> isAuthenticated() {
        return (authentication, context) -> {
            Authentication auth = authentication.get();
            boolean isAuthenticated = auth != null
                && auth.isAuthenticated()
                && auth instanceof AnonymousAuthenticationToken == false;
            return new AuthorizationDecision(isAuthenticated);
        };
    }

    private AuthorizationManager<RequestAuthorizationContext> hasRole(Role role) {
        return (authentication, context) -> {
            if (isAuthenticated().authorize(authentication, context).isGranted() == false) {
                return new AuthorizationDecision(false);
            }

            AuthUserDetails userDetails = (AuthUserDetails)authentication.get().getPrincipal();
            boolean hasRole = userDetails.getRole().ordinal() >= role.ordinal();
            return new AuthorizationDecision(hasRole);
        };
    }

    private AuthorizationManager<RequestAuthorizationContext> enforceRecentAuthentication() {
        return (authentication, context) -> {
            Cookie[] cookies = context.getRequest().getCookies();
            if (cookies == null) {
                return new AuthorizationDecision(false);
            }

            String refreshToken = Arrays.stream(cookies)
                .filter(cookie -> cookie.getName().equals(Cookies.REFRESH_TOKEN))
                .map(cookie -> cookie.getValue())
                .findFirst()
                .orElse(null);

            if (refreshToken == null) {
                return new AuthorizationDecision(false);
            }

            AuthToken authToken = authTokenService.findAuthTokenByToken(refreshToken);
            boolean isRecentAuthentication = authService.isRecentAuthentication(authToken);
            if (isRecentAuthentication == false) {
                authTokenService.revokeAllBySessionId(authToken.getSession().getId());
            }

            return new AuthorizationDecision(isRecentAuthentication);
        };
    }

    private AuthorizationManager<RequestAuthorizationContext> isSecureRole(Role role) {
        return satisfyAll(
            hasRole(role),
            enforceRecentAuthentication()
        );
    }
}
