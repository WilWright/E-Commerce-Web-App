package com.wilwright.authentication.security.user;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.wilwright.authentication.model.User;
import com.wilwright.authentication.service.UserService.Role;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class AuthUserDetails implements UserDetails {

    @Getter
    private final User user;

    public UUID getId() {
        return user.getId();
    }

    public String getEmail() {
        return user.getEmail();
    }

    public Role getRole() {
        return user.getRole();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    } 

    @Override
    public @Nullable String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(
            new SimpleGrantedAuthority(
                user.getRole().toString()));
    }
}
