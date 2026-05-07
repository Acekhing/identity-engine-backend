CREATE TABLE sms_provider_offerings (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    display_name VARCHAR(200) NOT NULL,
    provider     VARCHAR(50)  NOT NULL,
    api_key      VARCHAR(512) NOT NULL,
    api_secret   VARCHAR(512) NOT NULL,
    sender_id    VARCHAR(100) NOT NULL,
    enabled      BOOLEAN      NOT NULL DEFAULT true,
    created_at   TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT now()
);

INSERT INTO sms_provider_offerings (display_name, provider, api_key, api_secret, sender_id, enabled)
VALUES ('Mock (testing)', 'MOCK', 'mock-key', 'mock-secret', 'IdentityEngine', true);

ALTER TABLE clients
    ADD COLUMN preferred_sms_offering_id UUID REFERENCES sms_provider_offerings (id) ON DELETE SET NULL;

CREATE INDEX idx_clients_preferred_sms_offering_id ON clients (preferred_sms_offering_id);

DROP TABLE IF EXISTS sms_configs;
