CREATE TABLE sms_logs (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone      VARCHAR(20)  NOT NULL,
    provider   VARCHAR(50)  NOT NULL,
    status     VARCHAR(50)  NOT NULL,
    client_id  UUID         NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at TIMESTAMP    NOT NULL DEFAULT now(),

    CONSTRAINT fk_sms_logs_client FOREIGN KEY (client_id) REFERENCES clients (id) ON DELETE CASCADE
);

CREATE INDEX idx_sms_logs_client_id ON sms_logs (client_id);
CREATE INDEX idx_sms_logs_status ON sms_logs (status);
CREATE INDEX idx_sms_logs_created_at ON sms_logs (created_at);
