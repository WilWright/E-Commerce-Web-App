CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(50),
    password_hash VARCHAR(60),
    role VARCHAR(20),
    created_at TIMESTAMPTZ
);