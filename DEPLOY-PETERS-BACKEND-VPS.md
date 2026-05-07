## Deploy Identity Engine beside `peters-backend` (VPS)

This runbook deploys Id-Engine as a **sidecar compose project** that attaches to the existing `peters-backend` Docker network, without disturbing Postgres/Redis/.NET APIs/Nginx or SignOz.

### Assumptions

- The `peters-backend` stack is already running at `/opt/app/peters-backend`.
- `peters-backend` is using Docker Compose and has a network named `peters-backend_backend`.
- The Postgres container is reachable as `postgres:5432` **from containers on that network**.
- You will expose Id-Engine only behind the existing Nginx container (no host port).

### Network

| Setting | Value |
|--------|--------|
| **`BACKEND_NETWORK`** | `peters-backend_backend` |

This is the bridge network where `postgres`, `nginx`, `admin-api`, `student-api`, and `teachers-api` run.

Id-Engine joins this network so Nginx can proxy to **`http://identity-engine:8080`** (container DNS).

Set **`BACKEND_NETWORK=peters-backend_backend`** in `.env.identity` (copy from `.env.identity.example`).

### Postgres

- **Hostname/port (inside Docker)**: `postgres:5432` (same as your .NET `ConnectionStrings`).
- **Recommended DB**: create a **separate database** for Id-Engine (do not reuse `peters_school_db`).
- **JDBC URL**: `jdbc:postgresql://postgres:5432/identity_engine`

Create the database from the `peters-backend` directory:

```bash
cd /opt/app/peters-backend
docker compose exec postgres psql -U "${DB_USER}" -d postgres -c "CREATE DATABASE identity_engine;"
```

Notes:

- If you reuse the existing role, ensure the role behind `DB_USER` has rights on `identity_engine` (at minimum connect + create schema + DDL/DML as required by migrations).
- Host mapping like `127.0.0.1:5433→5432` remains unchanged; Id-Engine should connect **container-to-container**, not via host ports.

### SignOz and port `8080`

SignOz binds `0.0.0.0:8080` on the **host**.

Id-Engine should only `expose` `8080` on the **container** (no `ports:` mapping), so there is **no host port conflict**.

### Start Id-Engine sidecar

From the directory that contains `docker-compose.sidecar-existing-postgres.yml` (this repo: `Id-Engine/engine`):

```bash
cp .env.identity.example .env.identity
# Edit in .env.identity (minimum): DB_USER, DB_PASSWORD, APP_BASE_URL, APP_JWT_SECRET, APP_CORS_ALLOWED_ORIGINS

docker compose -f docker-compose.sidecar-existing-postgres.yml --env-file .env.identity up -d --build
```

Expected result:

- ZooKeeper + Kafka run in the sidecar compose project on its internal network.
- `identity-engine` is also attached to `peters-backend_backend` with DNS name `identity-engine`.

### Nginx

Choose one:

- **Subdomain**: `id.example.com` → proxy to `http://identity-engine:8080`
- **Path prefix**: `example.com/id-engine/` → proxy to `http://identity-engine:8080` (ensure base URL + path handling match Id-Engine expectations)

Use the snippets in `nginx.sidecar.example.conf`, then reload Nginx:

```bash
cd /opt/app/peters-backend
docker compose exec nginx nginx -t && docker compose exec nginx nginx -s reload
```

Set `APP_BASE_URL` to the exact public URL Nginx serves (subdomain vs path prefix).

### Quick checks

1) Confirm Nginx can reach Id-Engine on the Docker network (adjust endpoint if actuator is disabled):

```bash
cd /opt/app/peters-backend
docker compose exec nginx wget -qO- http://identity-engine:8080/actuator/health
```

2) Check container status/logs (sidecar project directory):

```bash
docker compose -f docker-compose.sidecar-existing-postgres.yml --env-file .env.identity ps
docker compose -f docker-compose.sidecar-existing-postgres.yml --env-file .env.identity logs -n 200 identity-engine
```

If (1) works, DNS/TLS + `proxy_pass` should work once DNS/certificates are correct.

### Rollback / stop

From `Id-Engine/engine`:

```bash
docker compose -f docker-compose.sidecar-existing-postgres.yml --env-file .env.identity down
```

This removes only the sidecar containers; it does not touch `peters-backend` containers or volumes.

### Troubleshooting

- **Nginx can’t resolve `identity-engine`**: verify the Id-Engine service is attached to `peters-backend_backend` and that `BACKEND_NETWORK` matches the real network name.
- **DB connection failures**: confirm `postgres` container name is exactly `postgres` on that network; verify `DB_USER` permissions on `identity_engine`.
- **Path-prefix deployments**: ensure `APP_BASE_URL` includes the prefix and that Nginx is rewriting/forwarding paths consistently.

### Observability

`observability` is a separate network from `peters-backend_backend`. Id-Engine doesn’t need it unless you later wire it to the same OpenTelemetry collector.

### Related files

| File | Purpose |
|------|--------|
| `docker-compose.sidecar-existing-postgres.yml` | Sidecar stack |
| `.env.identity.example` | Env template (`BACKEND_NETWORK` preset for this VPS) |
| `nginx.sidecar.example.conf` | Nginx snippets |
