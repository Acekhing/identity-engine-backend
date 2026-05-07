CREATE TABLE users (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone        VARCHAR(20)  NOT NULL,
    country      VARCHAR(100) NOT NULL,
    country_code VARCHAR(10)  NOT NULL,
    verified_at  TIMESTAMP,
    last_login   TIMESTAMP,
    created_at   TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT now(),
    client_id    UUID         NOT NULL,

    CONSTRAINT fk_users_client FOREIGN KEY (client_id) REFERENCES clients (id) ON DELETE CASCADE
);

CREATE INDEX idx_users_phone ON users (phone);
CREATE INDEX idx_users_client_id ON users (client_id);
