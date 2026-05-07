# Architecture

This document describes the system design, project structure, and patterns used in IdentityEngine.

## High-Level Design

IdentityEngine follows a layered architecture with clear separation of concerns:

```
┌──────────────────────────────────────────────────────────┐
│                     HTTP Clients                         │
└──────────────────────────┬───────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────┐
│                   Controller Layer                       │
│  REST endpoints, request validation, HTTP status codes   │
│  ClientController, UserController, AuthSessionController,│
│  AuthChallengeController                                 │
└──────────────────────────┬───────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────┐
│                    Service Layer                         │
│  Business logic, entity mapping, orchestration           │
│  ClientServiceImpl, UserServiceImpl,                     │
│  AuthSessionServiceImpl, AuthChallengeServiceImpl        │
└──────────────────────────┬───────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────┐
│                Unit of Work / Repository Layer           │
│  Data access, transaction management, persistence        │
│  UnitOfWork, ClientRepository, UserRepository,           │
│  AuthSessionRepository, AuthChallengeRepository          │
└──────────────────────────┬───────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────┐
│                     PostgreSQL                           │
│  Schema managed by Flyway migrations                     │
└──────────────────────────────────────────────────────────┘
```

## Project Structure

```
engine/src/main/java/com/identityengine/engine/
├── EngineApplication.java              # Spring Boot entry point
├── config/
│   ├── GlobalExceptionHandler.java     # Centralized error handling
│   └── SwaggerConfig.java             # OpenAPI/Swagger configuration
├── controllers/
│   ├── ClientController.java           # /api/clients
│   ├── UserController.java             # /api/users
│   ├── AuthSessionController.java      # /api/auth-sessions
│   └── AuthChallengeController.java    # /api/auth-challenges
├── services/
│   ├── interfaces/
│   │   ├── IClientService.java
│   │   ├── IUserService.java
│   │   ├── IAuthSessionService.java
│   │   └── IAuthChallengeService.java
│   └── implementations/
│       ├── ClientServiceImpl.java
│       ├── UserServiceImpl.java
│       ├── AuthSessionServiceImpl.java
│       └── AuthChallengeServiceImpl.java
├── dtos/
│   ├── client/
│   │   ├── CreateClientDto.java
│   │   ├── UpdateClientDto.java
│   │   └── ClientResponseDto.java
│   ├── user/
│   │   ├── CreateUserDto.java
│   │   ├── UpdateUserDto.java
│   │   └── UserResponseDto.java
│   ├── authsession/
│   │   ├── CreateAuthSessionDto.java
│   │   ├── UpdateAuthSessionDto.java
│   │   └── AuthSessionResponseDto.java
│   └── authchallenge/
│       ├── CreateAuthChallengeDto.java
│       ├── UpdateAuthChallengeDto.java
│       └── AuthChallengeResponseDto.java
└── data/
    ├── entities/
    │   ├── BaseEntity.java             # Shared id, createdAt, updatedAt
    │   ├── Client.java
    │   ├── User.java
    │   ├── AuthSession.java
    │   └── AuthChallenge.java
    ├── repositories/
    │   ├── ClientRepository.java
    │   ├── UserRepository.java
    │   ├── AuthSessionRepository.java
    │   └── AuthChallengeRepository.java
    └── dbcontext/
        ├── IUnitOfWork.java            # Unit of Work interface
        └── UnitOfWork.java             # Unit of Work implementation
```

## Design Patterns

### Unit of Work

The `UnitOfWork` class aggregates all repositories behind a single interface (`IUnitOfWork`), giving services a single point of access to the persistence layer. The `complete()` method flushes pending changes to the database via `EntityManager.flush()`.

```
IUnitOfWork
├── getClientRepository()        → ClientRepository
├── getUserRepository()          → UserRepository
├── getAuthSessionRepository()   → AuthSessionRepository
├── getAuthChallengeRepository() → AuthChallengeRepository
└── complete()                   → flushes EntityManager
```

Services inject `IUnitOfWork` rather than individual repositories, keeping the dependency surface minimal and enabling consistent transaction handling.

### DTO Pattern

The application enforces a strict boundary between API contracts and internal entities:

- **Create DTOs** (`CreateClientDto`, etc.) -- Carry validated input for entity creation. Annotated with Jakarta Validation constraints (`@NotBlank`, `@NotNull`).
- **Update DTOs** (`UpdateClientDto`, etc.) -- Carry validated input for entity updates.
- **Response DTOs** (`ClientResponseDto`, etc.) -- Define the shape of API responses. Entities are never directly serialized.

This separation prevents accidental field exposure and allows the API contract to evolve independently of the database schema.

### Interface-Based Services

Each service is defined by an interface (`IClientService`, `IUserService`, etc.) with a corresponding implementation. This enables:

- Loose coupling between controllers and business logic
- Easy substitution for testing (mock implementations)
- Clear contract definition for each domain operation

### Global Exception Handling

`GlobalExceptionHandler` (annotated with `@RestControllerAdvice`) centralizes all error formatting:

| Exception | HTTP Status | Response |
|-----------|-------------|----------|
| `EntityNotFoundException` | 404 | `{ timestamp, status, error, message }` |
| `MethodArgumentNotValidException` | 400 | `{ timestamp, status, error, errors: { field: message } }` |
| `Exception` (catch-all) | 500 | `{ timestamp, status, error, message }` |

### Base Entity

All JPA entities extend `BaseEntity`, which provides:

- `id` (UUID, auto-generated)
- `createdAt` (set via `@PrePersist`)
- `updatedAt` (set via `@PrePersist` and `@PreUpdate`)

This ensures consistent primary key generation and audit timestamps across all tables.

## Domain Model Relationships

```
Client (1) ──── owns ────▶ (N) User
User   (1) ── initiates ──▶ (N) AuthSession
AuthSession (1) ─ triggers ─▶ (N) AuthChallenge
```

- A **Client** can have many **Users** (multi-tenant)
- A **User** can have many **AuthSessions** (multiple login attempts)
- An **AuthSession** can have many **AuthChallenges** (retry OTP delivery)
- All relationships cascade on delete -- removing a client purges everything beneath it

## Configuration

| Concern | Configuration | Location |
|---------|--------------|----------|
| Database | PostgreSQL connection, credentials | `application.yml` |
| JPA | Hibernate dialect, validation mode | `application.yml` |
| Flyway | Migration path, enable/disable | `application.yml` |
| Server | Port 8080 | `application.yml` |
| OpenAPI | Swagger UI and API docs paths | `application.yml` |
| Test overrides | In-memory DB, DDL auto, Flyway off | `application-test.yml` |
