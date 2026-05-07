-- Speeds up reuse lookup: pending user sessions by client via user join + expiry filter
CREATE INDEX idx_auth_sessions_user_id_expires_at ON auth_sessions (user_id, expires_at DESC);
