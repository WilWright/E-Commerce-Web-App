CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(50),
    password_hash VARCHAR(60),
    verification_code_hash VARCHAR(60),
    verification_token_hash VARCHAR(60),
    verification_token_expires_at TIMESTAMPTZ,
    is_verified BOOLEAN,
    role VARCHAR(20),
    created_at TIMESTAMPTZ
);