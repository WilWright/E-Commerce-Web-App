package com.wilwright.authentication.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.wilwright.authentication.exception.UserNotFoundException;
import com.wilwright.authentication.http.Headers;
import com.wilwright.authentication.http.Routes;
import com.wilwright.authentication.model.User;
import com.wilwright.authentication.model.User.Role;
import com.wilwright.authentication.security.AuthEntryPoint;
import com.wilwright.authentication.security.jwt.JwtFilter;
import com.wilwright.authentication.security.user.AuthUserDetails;
import com.wilwright.authentication.service.AuthService;
import lombok.AllArgsConstructor;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {

    private final AuthEntryPoint authEntryPoint;

    private final JwtFilter jwtFilter;

    private final AuthService authService;

    private final String ANY_ROUTE_MATCH = "/**";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        int[] defaultCompatibleVersions = new int[] { 1 };
        return http
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(e -> e.authenticationEntryPoint(authEntryPoint))
            .logout(logout -> logout.disable())
            .authorizeHttpRequests(request -> request
                .requestMatchers(
                    Routes.ERROR,
                    Routes.API_DOC
                ).permitAll()
                .requestMatchers(getRouteVersions(Routes.USER , defaultCompatibleVersions)).authenticated()
                .requestMatchers(getRouteVersions(Routes.ADMIN, defaultCompatibleVersions)).access(isSecureRole(Role.ADMIN))
                .requestMatchers(getRouteVersions(Routes.OWNER, defaultCompatibleVersions)).access(isSecureRole(Role.OWNER))
                .requestMatchers(getRouteVersions(Routes.EMPTY, defaultCompatibleVersions)).permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    public static User getAuthenticatedUserFromContext(boolean errorIfUnauthenticated) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            if (errorIfUnauthenticated) {
                throw new UserNotFoundException("From security context");
            } else {
                return null;
            }
        }

        AuthUserDetails userDetails = (AuthUserDetails)authentication.getPrincipal();
        return userDetails.getUser();
    }

    private String[] getRouteVersions(String route, int... versions) {
        String[] routes = new String[versions.length];
        for (int i = 0; i < versions.length; i++) {
            routes[i] = Routes.V + versions[i] + route + ANY_ROUTE_MATCH;
        }
        return routes;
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

    private AuthorizationManager<RequestAuthorizationContext> isVerified() {
        return (authentication, context) -> {
            if (isAuthenticated().authorize(authentication, context).isGranted() == false) {
                return new AuthorizationDecision(false);
            }

            AuthUserDetails userDetails = (AuthUserDetails)authentication.get().getPrincipal();
            boolean isVerified = userDetails.getUser().isVerified();
            return new AuthorizationDecision(isVerified);
        };
    }

    private AuthorizationManager<RequestAuthorizationContext> enforceRecentAuthentication() {
        return (authentication, context) -> {
            authService.HandleDefaultRecentAuthentication(context.getRequest().getHeader(Headers.AUTHORIZATION));
            return new AuthorizationDecision(true);
        };
    }

    private AuthorizationManager<RequestAuthorizationContext> isSecureRole(Role role) {
        return satisfyAll(
            hasRole(role),
            isVerified(),
            enforceRecentAuthentication()
        );
    }
}
