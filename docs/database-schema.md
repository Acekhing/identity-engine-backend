# Database Schema

IdentityEngine uses PostgreSQL with Flyway for version-controlled schema migrations. Hibernate is configured in `validate` mode, meaning it verifies the JPA entity mappings against the database schema at startup but never modifies it -- all schema changes go through Flyway.

## Entity-Relationship Diagram

```
┌─────────────┐       ┌─────────────┐       ┌────────────────┐       ┌─────────────────┐
│   clients   │       │    users    │       │ auth_sessions  │       │ auth_challenges │
├─────────────┤       ├─────────────┤       ├────────────────┤       ├─────────────────┤
│ id (PK)     │──1:N─▶│ id (PK)     │──1:N─▶│ id (PK)        │──1:N─▶│ id (PK)         │
│ name        │       │ phone       │       │ redirect_uri   │       │ phone           │
│ redirect_uri│       │ country     │       │ state          │       │ channel         │
│ api_key     │       │ country_code│       │ pkce_challenge │       │ otp_hash        │
│ status      │       │ verified_at │       │ expires_at     │       │ status          │
│ created_at  │       │ last_login  │       │ created_at     │       │ expires_at      │
│ updated_at  │       │ created_at  │       │ updated_at     │       │ attempts        │
│             │       │ updated_at  │       │ user_id (FK)   │       │ created_at      │
│             │       │ client_id(FK)│       │                │       │ updated_at      │
│             │       │             │       │                │       │ session_id (FK) │
└─────────────┘       └─────────────┘       └────────────────┘       └─────────────────┘
```

All foreign keys use `ON DELETE CASCADE`, so deleting a parent entity removes all its descendants.

---

## Tables

### `clients`

Registered applications that use IdentityEngine for authentication.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | `UUID` | PK, default `gen_random_uuid()` | Unique identifier |
| `name` | `VARCHAR(255)` | NOT NULL | Application display name |
| `redirect_uri` | `VARCHAR(2048)` | NOT NULL | OAuth redirect URI |
| `api_key` | `VARCHAR(255)` | NOT NULL, UNIQUE | API key for client identification |
| `status` | `VARCHAR(50)` | NOT NULL | Current status (e.g., `active`, `inactive`) |
| `created_at` | `TIMESTAMP` | NOT NULL, default `now()` | Record creation timestamp |
| `updated_at` | `TIMESTAMP` | NOT NULL, default `now()` | Last modification timestamp |

**Indexes:**

| Index | Column(s) | Purpose |
|-------|-----------|---------|
| `idx_clients_api_key` | `api_key` | Fast lookup by API key |
| `idx_clients_status` | `status` | Filter clients by status |

**Migration:** `V1__create_clients_table.sql`

---

### `users`

Phone-based end users, each belonging to a single client.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | `UUID` | PK, default `gen_random_uuid()` | Unique identifier |
| `phone` | `VARCHAR(20)` | NOT NULL | Phone number |
| `country` | `VARCHAR(100)` | NOT NULL | Country name |
| `country_code` | `VARCHAR(10)` | NOT NULL | Phone country code (e.g., `+1`) |
| `verified_at` | `TIMESTAMP` | Nullable | When the phone was verified |
| `last_login` | `TIMESTAMP` | Nullable | Most recent login timestamp |
| `created_at` | `TIMESTAMP` | NOT NULL, default `now()` | Record creation timestamp |
| `updated_at` | `TIMESTAMP` | NOT NULL, default `now()` | Last modification timestamp |
| `client_id` | `UUID` | NOT NULL, FK → `clients(id)` | Parent client |

**Indexes:**

| Index | Column(s) | Purpose |
|-------|-----------|---------|
| `idx_users_phone` | `phone` | Fast lookup by phone number |
| `idx_users_client_id` | `client_id` | Find all users for a client |

**Migration:** `V2__create_users_table.sql`

---

### `auth_sessions`

OAuth-style authorization sessions with PKCE support.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | `UUID` | PK, default `gen_random_uuid()` | Unique identifier |
| `redirect_uri` | `VARCHAR(2048)` | NOT NULL | Post-authorization redirect target |
| `state` | `VARCHAR(255)` | NOT NULL | CSRF protection state parameter |
| `pkce_challenge` | `VARCHAR(255)` | NOT NULL | PKCE code challenge (S256) |
| `expires_at` | `TIMESTAMP` | NOT NULL | Session expiration time |
| `created_at` | `TIMESTAMP` | NOT NULL, default `now()` | Record creation timestamp |
| `updated_at` | `TIMESTAMP` | NOT NULL, default `now()` | Last modification timestamp |
| `user_id` | `UUID` | NOT NULL, FK → `users(id)` | User who initiated the session |

**Indexes:**

| Index | Column(s) | Purpose |
|-------|-----------|---------|
| `idx_auth_sessions_user_id` | `user_id` | Find sessions for a user |
| `idx_auth_sessions_state` | `state` | Look up sessions by state parameter |

**Migration:** `V3__create_auth_sessions_table.sql`

---

### `auth_challenges`

OTP verification challenges tied to an auth session.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | `UUID` | PK, default `gen_random_uuid()` | Unique identifier |
| `phone` | `VARCHAR(20)` | NOT NULL | Phone number the OTP was sent to |
| `channel` | `VARCHAR(50)` | NOT NULL | Delivery channel (e.g., `sms`, `whatsapp`) |
| `otp_hash` | `VARCHAR(255)` | NOT NULL | Hashed OTP value |
| `status` | `VARCHAR(50)` | NOT NULL | Challenge status (`pending`, `verified`, `expired`) |
| `expires_at` | `TIMESTAMP` | NOT NULL | Challenge expiration time |
| `attempts` | `INT` | NOT NULL, default `0` | Number of verification attempts |
| `created_at` | `TIMESTAMP` | NOT NULL, default `now()` | Record creation timestamp |
| `updated_at` | `TIMESTAMP` | NOT NULL, default `now()` | Last modification timestamp |
| `session_id` | `UUID` | NOT NULL, FK → `auth_sessions(id)` | Parent auth session |

**Indexes:**

| Index | Column(s) | Purpose |
|-------|-----------|---------|
| `idx_auth_challenges_session_id` | `session_id` | Find challenges for a session |
| `idx_auth_challenges_status` | `status` | Filter challenges by status |

**Migration:** `V4__create_auth_challenges_table.sql`

---

## Migrations

Flyway migrations live in `src/main/resources/db/migration/` and follow the naming convention `V{version}__{description}.sql`.

| Version | File | Description |
|---------|------|-------------|
| V1 | `V1__create_clients_table.sql` | Creates the `clients` table with indexes |
| V2 | `V2__create_users_table.sql` | Creates the `users` table with FK to `clients` |
| V3 | `V3__create_auth_sessions_table.sql` | Creates the `auth_sessions` table with FK to `users` |
| V4 | `V4__create_auth_challenges_table.sql` | Creates the `auth_challenges` table with FK to `auth_sessions` |

### Adding a New Migration

1. Create a new SQL file in `src/main/resources/db/migration/` following the naming convention:

   ```
   V5__description_of_change.sql
   ```

2. Write your DDL statements in the file.

3. Restart the application -- Flyway will automatically detect and apply the new migration.

4. Flyway tracks applied migrations in the `flyway_schema_history` table. Never modify an already-applied migration; always create a new version.
