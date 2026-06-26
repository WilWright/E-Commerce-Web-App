package com.wilwright.authentication.service;

import java.util.Collections;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.wilwright.authentication.model.Role;
import com.wilwright.authentication.model.User;
import com.wilwright.authentication.repository.RoleRepository;
import com.wilwright.authentication.repository.UserRepository;
import com.wilwright.authentication.security.user.AuthUserDetails;

import jakarta.persistence.EntityExistsException;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService {

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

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
        user.setPassword(passwordEncoder.encode(password));

        Role roles = roleRepository.findByName("User").get();
        user.setRoles(Collections.singletonList(roles));

        userRepository.save(user);

        return new AuthUserDetails(user);
    }
}
