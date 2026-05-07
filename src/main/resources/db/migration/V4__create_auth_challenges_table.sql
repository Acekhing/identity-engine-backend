CREATE TABLE auth_challenges (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone      VARCHAR(20)  NOT NULL,
    channel    VARCHAR(50)  NOT NULL,
    otp_hash   VARCHAR(255) NOT NULL,
    status     VARCHAR(50)  NOT NULL,
    expires_at TIMESTAMP    NOT NULL,
    attempts   INT          NOT NULL DEFAULT 0,
    created_at TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at TIMESTAMP    NOT NULL DEFAULT now(),
    session_id UUID         NOT NULL,

    CONSTRAINT fk_auth_challenges_session FOREIGN KEY (session_id) REFERENCES auth_sessions (id) ON DELETE CASCADE
);

CREATE INDEX idx_auth_challenges_session_id ON auth_challenges (session_id);
CREATE INDEX idx_auth_challenges_status ON auth_challenges (status);
