ALTER TABLE clients ADD COLUMN api_key_id UUID;
ALTER TABLE clients ADD COLUMN portal_user_id UUID;

INSERT INTO api_keys (id, portal_user_id, name, purpose, key_value, status, created_at, updated_at)
SELECT
    gen_random_uuid(),
    (SELECT id FROM portal_users WHERE email = 'admin' LIMIT 1),
    'Legacy',
    'Backfilled from clients.api_key',
    c.api_key,
    'Active',
    c.created_at,
    c.updated_at
FROM clients c
WHERE c.api_key IS NOT NULL;

UPDATE clients c
SET api_key_id     = ak.id,
    portal_user_id = ak.portal_user_id
FROM api_keys ak
WHERE ak.key_value = c.api_key;

ALTER TABLE clients
    ADD CONSTRAINT fk_clients_api_key FOREIGN KEY (api_key_id) REFERENCES api_keys (id),
    ADD CONSTRAINT fk_clients_portal_user FOREIGN KEY (portal_user_id) REFERENCES portal_users (id),
    ADD CONSTRAINT uq_clients_api_key_id UNIQUE (api_key_id);

ALTER TABLE clients ALTER COLUMN portal_user_id SET NOT NULL;

DROP INDEX IF EXISTS idx_clients_api_key;
ALTER TABLE clients DROP COLUMN api_key;

CREATE INDEX idx_clients_portal_user_id ON clients (portal_user_id);
