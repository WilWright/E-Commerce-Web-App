package com.wilwright.authentication.service;

import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wilwright.authentication.exception.UserNotFoundException;
import com.wilwright.authentication.model.User;
import com.wilwright.authentication.repository.UserRepository;
import com.wilwright.authentication.security.user.AuthUserDetails;

import jakarta.persistence.EntityExistsException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService {

    public enum Role {
        USER,
        ADMIN,
        OWNER
    }

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    public UserDetails login(String email, String password) {
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password);
        Authentication authentication = authenticationManager.authenticate(token);
        return (UserDetails)authentication.getPrincipal();
    }

    public UserDetails register(String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new EntityExistsException();
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.USER);
        userRepository.save(user);

        return new AuthUserDetails(user);
    }

    @Transactional
    public void setUserRole(UUID userId, Role role) throws UserNotFoundException {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException(userId.toString()));

        user.setRole(role);
    }
}
