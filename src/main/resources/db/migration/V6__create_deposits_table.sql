CREATE TABLE deposits (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    amount     DECIMAL(12, 2) NOT NULL,
    currency   VARCHAR(10)    NOT NULL DEFAULT 'GHS',
    status     VARCHAR(50)    NOT NULL DEFAULT 'PENDING',
    reference  VARCHAR(255)   NOT NULL UNIQUE,
    paid_at    TIMESTAMP,
    created_at TIMESTAMP      NOT NULL DEFAULT now(),
    updated_at TIMESTAMP      NOT NULL DEFAULT now(),
    client_id  UUID           NOT NULL,

    CONSTRAINT fk_deposits_client FOREIGN KEY (client_id) REFERENCES clients (id) ON DELETE CASCADE
);

CREATE INDEX idx_deposits_client_id ON deposits (client_id);
CREATE INDEX idx_deposits_status ON deposits (status);
CREATE INDEX idx_deposits_reference ON deposits (reference);
