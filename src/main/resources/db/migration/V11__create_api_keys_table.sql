CREATE TABLE api_keys (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    portal_user_id  UUID         NOT NULL,
    name            VARCHAR(120) NOT NULL,
    purpose         VARCHAR(255) NOT NULL,
    key_value       VARCHAR(64)  NOT NULL UNIQUE,
    status          VARCHAR(20)  NOT NULL DEFAULT 'Active',
    last_used_at    TIMESTAMP,
    revoked_at      TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT now(),

    CONSTRAINT fk_api_keys_portal_user FOREIGN KEY (portal_user_id) REFERENCES portal_users (id) ON DELETE CASCADE
);

CREATE INDEX idx_api_keys_portal_user_id ON api_keys (portal_user_id);
CREATE INDEX idx_api_keys_key_value ON api_keys (key_value);
CREATE INDEX idx_api_keys_status ON api_keys (status);
