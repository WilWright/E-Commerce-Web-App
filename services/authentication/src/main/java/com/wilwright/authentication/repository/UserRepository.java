package com.wilwright.authentication.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.wilwright.authentication.model.User;
import com.wilwright.authentication.model.User.Role;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByVerificationCodeHash(String codeHash);
    Optional<User> findByVerificationTokenHash(String tokenHash);
    Boolean existsByEmail(String email);
    Boolean existsByRole(Role role);
}
