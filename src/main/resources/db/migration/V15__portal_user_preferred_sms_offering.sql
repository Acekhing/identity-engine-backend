ALTER TABLE portal_users
    ADD COLUMN preferred_sms_offering_id UUID REFERENCES sms_provider_offerings (id) ON DELETE SET NULL;

UPDATE portal_users pu
SET preferred_sms_offering_id = sub.preferred_sms_offering_id
FROM (
    SELECT DISTINCT ON (portal_user_id) portal_user_id, preferred_sms_offering_id
    FROM clients
    WHERE preferred_sms_offering_id IS NOT NULL
    ORDER BY portal_user_id, updated_at DESC NULLS LAST
) sub
WHERE pu.id = sub.portal_user_id;

CREATE INDEX idx_portal_users_preferred_sms_offering_id ON portal_users (preferred_sms_offering_id);

DROP INDEX IF EXISTS idx_clients_preferred_sms_offering_id;

ALTER TABLE clients
    DROP COLUMN preferred_sms_offering_id;
