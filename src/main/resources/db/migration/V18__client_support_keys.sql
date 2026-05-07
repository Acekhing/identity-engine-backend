-- Human-readable support keys for tickets (DEV-* / APP-*), stable from entity UUIDs.

ALTER TABLE portal_users ADD COLUMN user_support_key VARCHAR(20) NULL;

UPDATE portal_users
SET user_support_key = 'DEV-' || UPPER(SUBSTRING(REPLACE(id::text, '-', '') FROM 1 FOR 12));

ALTER TABLE portal_users ALTER COLUMN user_support_key SET NOT NULL;

CREATE UNIQUE INDEX ux_portal_users_user_support_key ON portal_users (user_support_key);

ALTER TABLE clients
    ADD COLUMN client_support_key VARCHAR(20) NULL,
    ADD COLUMN user_support_key VARCHAR(20) NULL;

UPDATE clients c
SET client_support_key = 'APP-' || UPPER(SUBSTRING(REPLACE(c.id::text, '-', '') FROM 1 FOR 12)),
    user_support_key = pu.user_support_key
FROM portal_users pu
WHERE c.portal_user_id = pu.id;

ALTER TABLE clients ALTER COLUMN client_support_key SET NOT NULL;
ALTER TABLE clients ALTER COLUMN user_support_key SET NOT NULL;

CREATE UNIQUE INDEX ux_clients_client_support_key ON clients (client_support_key);
