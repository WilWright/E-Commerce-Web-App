CREATE TABLE sessions (
    id UUID PRIMARY KEY,
    device_info TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    user_id UUID REFERENCES users(id)
);