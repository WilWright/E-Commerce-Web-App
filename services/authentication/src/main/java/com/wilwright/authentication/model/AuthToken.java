package com.wilwright.authentication.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "auth_tokens")
@Data
public class AuthToken {

    public enum Status {
        ACTIVE,
        ROTATED,
        REVOKED
    }

    public enum RevocationReason {
        LOGOUT,
        REQUIRED_RECENT_AUTHENTICATION,
        PASSWORD_CHANGED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Enumerated(EnumType.STRING)
    private RevocationReason revocationReason;

    @NotNull
    private String tokenHash;

    @NotNull
    private Instant createdAt = Instant.now();

    private Instant expiresAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private Session session;

    public boolean isActiveAndCurrent() {
        return status == Status.ACTIVE && expiresAt.isAfter(Instant.now());
    }
}
