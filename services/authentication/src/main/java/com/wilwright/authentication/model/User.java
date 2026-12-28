package com.wilwright.authentication.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {

    public enum Role {
        USER,
        ADMIN,
        OWNER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    private String email;
    
    private String passwordHash;

    private String verificationCodeHash;
    
    private String verificationTokenHash;

    private Instant verificationTokenExpiresAt;

    private boolean isVerified;

    @Enumerated(EnumType.STRING)
    private Role role;

    @NotNull
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "user")
    private List<Session> sessions;
}
