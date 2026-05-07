# IdentityEngine Documentation

IdentityEngine is a phone-based identity and authentication engine built with Spring Boot. It provides the foundational CRUD layer and data model for managing clients, users, authentication sessions, and OTP challenges in an OAuth-style flow.

## Table of Contents

| Document | Description |
|----------|-------------|
| [Getting Started](getting-started.md) | Prerequisites, setup, and running the application |
| [Architecture](architecture.md) | System design, project structure, and design patterns |
| [API Reference](api-reference.md) | Complete REST API documentation with request/response examples |
| [Database Schema](database-schema.md) | Entity-relationship model, tables, indexes, and migrations |

## Overview

IdentityEngine is designed as a multi-tenant identity platform where **clients** (applications) register users via phone numbers and authenticate them through OTP challenges. The domain model follows a clear hierarchy:

```
Client ─── owns ──▶ User ─── initiates ──▶ AuthSession ─── triggers ──▶ AuthChallenge
```

- **Client** -- A registered application with an API key and redirect URI
- **User** -- A phone-based end user, scoped to a specific client
- **AuthSession** -- An OAuth-style authorization session with PKCE and state parameters
- **AuthChallenge** -- An OTP verification challenge sent via a channel (e.g., SMS)

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Java 25 |
| Framework | Spring Boot 3.5.x |
| Database | PostgreSQL |
| ORM | Hibernate / Spring Data JPA |
| Migrations | Flyway |
| Validation | Jakarta Bean Validation |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Build Tool | Maven |

## Quick Start

```bash
# Ensure PostgreSQL is running on localhost:5432
# Default database: postgres, user: postgres, password: postgres

cd engine
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080` and Swagger UI at `http://localhost:8080/swagger-ui.html`.
