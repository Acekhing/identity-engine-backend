ALTER TABLE sms_provider_offerings
    ADD COLUMN price_per_sms NUMERIC(14, 4) NOT NULL DEFAULT 0;

UPDATE sms_provider_offerings
SET price_per_sms = 1.0000
WHERE provider = 'MOCK';

ALTER TABLE sms_logs
    ADD COLUMN charge_amount_ghs NUMERIC(14, 4) NULL;

ALTER TABLE sms_logs
    ADD COLUMN sms_provider_offering_id UUID NULL REFERENCES sms_provider_offerings (id) ON DELETE SET NULL;

CREATE INDEX idx_sms_logs_sms_provider_offering_id ON sms_logs (sms_provider_offering_id);
