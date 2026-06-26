package com.wilwright.authentication.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.wilwright.authentication.model.Token;

@Repository
public interface TokenRepository extends JpaRepository<Token, UUID> {
    Optional<Token> findByTokenHash(String tokenHash);
    List<Token> findAllBySessionId(UUID sessionId);
}
