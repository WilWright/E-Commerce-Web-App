CREATE TABLE auth_tokens (
    id UUID PRIMARY KEY,
    status VARCHAR(20) NOT NULL,
    revocation_reason VARCHAR(30),
    token_hash VARCHAR(60) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ,
    session_id UUID REFERENCES sessions(id)
);