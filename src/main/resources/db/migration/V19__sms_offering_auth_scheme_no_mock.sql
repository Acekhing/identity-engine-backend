-- Remove seeded Mock offering; platform default is an admin-configured Hubtel row.
DELETE FROM sms_provider_offerings WHERE provider = 'MOCK';

ALTER TABLE sms_provider_offerings
    DROP COLUMN IF EXISTS api_secret,
    DROP COLUMN IF EXISTS sender_id;

ALTER TABLE sms_provider_offerings
    ADD COLUMN auth_scheme VARCHAR(32) NOT NULL DEFAULT 'API_KEY';

ALTER TABLE sms_provider_offerings
    ADD CONSTRAINT chk_sms_offering_auth_scheme
        CHECK (auth_scheme IN ('BASIC', 'API_KEY', 'BEARER'));

ALTER TABLE sms_provider_offerings
    ALTER COLUMN auth_scheme DROP DEFAULT;
