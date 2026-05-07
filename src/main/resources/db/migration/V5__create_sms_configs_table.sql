CREATE TABLE sms_configs (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider   VARCHAR(50)  NOT NULL,
    api_key    VARCHAR(512) NOT NULL,
    api_secret VARCHAR(512) NOT NULL,
    sender_id  VARCHAR(100) NOT NULL,
    active     BOOLEAN      NOT NULL DEFAULT true,
    created_at TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at TIMESTAMP    NOT NULL DEFAULT now(),
    client_id  UUID         NOT NULL,

    CONSTRAINT fk_sms_configs_client FOREIGN KEY (client_id) REFERENCES clients (id) ON DELETE CASCADE
);

CREATE INDEX idx_sms_configs_client_id ON sms_configs (client_id);
CREATE INDEX idx_sms_configs_provider ON sms_configs (provider);
