# Getting Started

This guide walks you through setting up and running IdentityEngine locally.

## Prerequisites

| Requirement | Version | Notes |
|-------------|---------|-------|
| **Java** | 25+ | Required by the project's `pom.xml` |
| **Maven** | 3.9+ | Or use the included Maven Wrapper (`./mvnw`) |
| **PostgreSQL** | 14+ | Must be running and accessible on `localhost:5432` |

## Database Setup

1. **Install PostgreSQL** if you haven't already. On macOS with Homebrew:

   ```bash
   brew install postgresql@16
   brew services start postgresql@16
   ```

2. **Create the database** (the default configuration uses the `postgres` database):

   ```bash
   psql -U postgres
   ```

   If you prefer a dedicated database, create one and update `application.yml` accordingly:

   ```sql
   CREATE DATABASE identity_engine;
   ```

3. **Verify connectivity:**

   ```bash
   psql -U postgres -h localhost -p 5432 -c "SELECT 1"
   ```

The default connection settings in `application.yml` are:

| Property | Value |
|----------|-------|
| URL | `jdbc:postgresql://localhost:5432/postgres` |
| Username | `postgres` |
| Password | `postgres` |

Modify `src/main/resources/application.yml` if your setup differs.

## Building the Application

From the `engine/` directory:

```bash
# Using the Maven Wrapper (no Maven installation required)
./mvnw clean package

# Or with a system Maven installation
mvn clean package
```

This compiles the code, runs tests, and produces an executable JAR in `target/`.

## Running the Application

### Option 1: Maven Spring Boot Plugin

```bash
./mvnw spring-boot:run
```

### Option 2: Executable JAR

```bash
java -jar target/engine-0.0.1-SNAPSHOT.jar
```

On startup, Flyway will automatically apply any pending database migrations. You should see log output confirming the migrations:

```
Flyway Community Edition ...
Successfully applied 4 migration(s) to schema "public"
```

## Verifying the Setup

Once the application is running, verify it's working:

### Health Check

```bash
curl http://localhost:8080/api/clients
```

You should receive an empty JSON array `[]` (no clients exist yet).

### Swagger UI

Open your browser and navigate to:

```
http://localhost:8080/swagger-ui.html
```

This provides an interactive API explorer where you can test all endpoints.

### OpenAPI Spec

The raw OpenAPI 3.0 specification is available at:

```
http://localhost:8080/api-docs
```

## Your First API Calls

### 1. Create a Client

```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Content-Type: application/json" \
  -d '{
    "name": "My Test App",
    "redirectUri": "https://example.com/callback",
    "apiKey": "ak_test_001",
    "status": "active"
  }'
```

Note the returned `id` -- you'll need it in the next step.

### 2. Create a User

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "phone": "+1234567890",
    "country": "United States",
    "countryCode": "+1",
    "clientId": "<client-id-from-step-1>"
  }'
```

### 3. Create an Auth Session

```bash
curl -X POST http://localhost:8080/api/auth-sessions \
  -H "Content-Type: application/json" \
  -d '{
    "redirectUri": "https://example.com/callback",
    "state": "random_csrf_state",
    "pkceChallenge": "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",
    "expiresAt": "2026-12-31T23:59:59",
    "userId": "<user-id-from-step-2>"
  }'
```

### 4. Create an Auth Challenge

```bash
curl -X POST http://localhost:8080/api/auth-challenges \
  -H "Content-Type: application/json" \
  -d '{
    "phone": "+1234567890",
    "channel": "sms",
    "otpHash": "$2a$10$exampleHashedOtpValue",
    "status": "pending",
    "expiresAt": "2026-12-31T23:59:59",
    "sessionId": "<session-id-from-step-3>"
  }'
```

## Running Tests

```bash
./mvnw test
```

Tests use the `test` profile (`application-test.yml`), which configures:

- A separate `identity_engine_test` database
- `ddl-auto: create-drop` (schema is recreated per test run)
- Flyway disabled (Hibernate manages the schema directly)

Make sure the `identity_engine_test` database exists before running tests:

```bash
psql -U postgres -c "CREATE DATABASE identity_engine_test"
```

## Configuration Reference

All configuration lives in `src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: identity-engine

  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.PostgreSQLDialect

  flyway:
    enabled: true
    locations: classpath:db/migration

server:
  port: 8080

springdoc:
  api-docs:
    path: /api-docs
  swagger-ui:
    path: /swagger-ui.html
```

### Environment-Specific Overrides

You can override any property via environment variables:

```bash
# Use a different database
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/identity_engine
export SPRING_DATASOURCE_USERNAME=myuser
export SPRING_DATASOURCE_PASSWORD=mypassword

# Change the server port
export SERVER_PORT=9090

./mvnw spring-boot:run
```

Or pass them as command-line arguments:

```bash
java -jar target/engine-0.0.1-SNAPSHOT.jar \
  --spring.datasource.url=jdbc:postgresql://db-host:5432/identity_engine \
  --server.port=9090
```
