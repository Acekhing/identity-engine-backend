CREATE TABLE auth_sessions (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    redirect_uri   VARCHAR(2048) NOT NULL,
    state          VARCHAR(255)  NOT NULL,
    pkce_challenge VARCHAR(255)  NOT NULL,
    expires_at     TIMESTAMP     NOT NULL,
    created_at     TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at     TIMESTAMP     NOT NULL DEFAULT now(),
    user_id        UUID          NOT NULL,

    CONSTRAINT fk_auth_sessions_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE INDEX idx_auth_sessions_user_id ON auth_sessions (user_id);
CREATE INDEX idx_auth_sessions_state ON auth_sessions (state);
