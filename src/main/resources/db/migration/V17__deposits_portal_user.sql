ALTER TABLE deposits
    ADD COLUMN portal_user_id UUID REFERENCES portal_users (id);

UPDATE deposits d
SET portal_user_id = c.portal_user_id
FROM clients c
WHERE d.client_id = c.id;

ALTER TABLE deposits
    ALTER COLUMN portal_user_id SET NOT NULL;

DROP INDEX IF EXISTS idx_deposits_client_id;

ALTER TABLE deposits
    DROP CONSTRAINT fk_deposits_client;

ALTER TABLE deposits
    DROP COLUMN client_id;

CREATE INDEX idx_deposits_portal_user_id ON deposits (portal_user_id);
