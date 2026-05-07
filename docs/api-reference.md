# API Reference

IdentityEngine exposes a RESTful API on port **8080**. All endpoints accept and return JSON. Interactive documentation is available via Swagger UI at `/swagger-ui.html`, and the raw OpenAPI spec at `/api-docs`.

## Base URL

```
http://localhost:8080
```

## Common Response Formats

### Success Responses

| Status | Meaning | Used By |
|--------|---------|---------|
| `200 OK` | Resource returned or updated successfully | GET, PUT |
| `201 Created` | Resource created successfully | POST |
| `204 No Content` | Resource deleted successfully | DELETE |

### Error Responses

All errors follow a consistent structure:

```json
{
  "timestamp": "2026-03-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Client not found with id: 550e8400-e29b-41d4-a716-446655440000"
}
```

**Validation errors** include a field-level breakdown:

```json
{
  "timestamp": "2026-03-01T12:00:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "name": "must not be blank",
    "apiKey": "must not be blank"
  }
}
```

| Status | Meaning |
|--------|---------|
| `400 Bad Request` | Validation failed on one or more fields |
| `404 Not Found` | Entity with the given ID does not exist |
| `500 Internal Server Error` | Unexpected server-side failure |

---

## Clients

Clients represent registered applications that use IdentityEngine for authentication.

### `GET /api/clients`

Returns all registered clients.

**Response:** `200 OK`

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "My Mobile App",
    "redirectUri": "https://myapp.com/callback",
    "apiKey": "ak_live_abc123",
    "status": "active",
    "createdAt": "2026-03-01T10:00:00",
    "updatedAt": "2026-03-01T10:00:00"
  }
]
```

### `GET /api/clients/{id}`

Returns a single client by UUID.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The client's unique identifier |

**Response:** `200 OK` -- Client object (same shape as above)

**Error:** `404 Not Found` if the client does not exist.

### `POST /api/clients`

Creates a new client.

**Request Body:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `name` | string | Yes | Display name for the client application |
| `redirectUri` | string | Yes | OAuth redirect URI for callbacks |
| `apiKey` | string | Yes | Unique API key for authenticating the client |
| `status` | string | Yes | Client status (e.g., `active`, `inactive`) |

**Example:**

```json
{
  "name": "My Mobile App",
  "redirectUri": "https://myapp.com/callback",
  "apiKey": "ak_live_abc123",
  "status": "active"
}
```

**Response:** `201 Created` -- The created client object.

### `PUT /api/clients/{id}`

Updates an existing client.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The client's unique identifier |

**Request Body:** Same fields as `POST /api/clients`.

**Response:** `200 OK` -- The updated client object.

### `DELETE /api/clients/{id}`

Deletes a client and all associated users, sessions, and challenges (cascade).

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The client's unique identifier |

**Response:** `204 No Content`

---

## Users

Users represent phone-based end users, each scoped to a single client.

### `GET /api/users`

Returns all users.

**Response:** `200 OK`

```json
[
  {
    "id": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
    "phone": "+1234567890",
    "country": "United States",
    "countryCode": "+1",
    "verifiedAt": null,
    "lastLogin": null,
    "clientId": "550e8400-e29b-41d4-a716-446655440000",
    "createdAt": "2026-03-01T10:30:00",
    "updatedAt": "2026-03-01T10:30:00"
  }
]
```

### `GET /api/users/{id}`

Returns a single user by UUID.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The user's unique identifier |

**Response:** `200 OK` -- User object.

**Error:** `404 Not Found` if the user does not exist.

### `POST /api/users`

Creates a new user under an existing client.

**Request Body:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `phone` | string | Yes | Phone number (e.g., `+1234567890`) |
| `country` | string | Yes | Country name |
| `countryCode` | string | Yes | Phone country code (e.g., `+1`) |
| `clientId` | UUID | Yes | ID of the parent client |

**Example:**

```json
{
  "phone": "+1234567890",
  "country": "United States",
  "countryCode": "+1",
  "clientId": "550e8400-e29b-41d4-a716-446655440000"
}
```

**Response:** `201 Created` -- The created user object.

**Error:** `404 Not Found` if the referenced `clientId` does not exist.

### `PUT /api/users/{id}`

Updates an existing user.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The user's unique identifier |

**Request Body:** Same fields as `POST /api/users`.

**Response:** `200 OK` -- The updated user object.

### `DELETE /api/users/{id}`

Deletes a user and all associated sessions and challenges (cascade).

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The user's unique identifier |

**Response:** `204 No Content`

---

## Auth Sessions

Auth sessions represent OAuth-style authorization sessions with PKCE support.

### `GET /api/auth-sessions`

Returns all auth sessions.

**Response:** `200 OK`

```json
[
  {
    "id": "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11",
    "redirectUri": "https://myapp.com/callback",
    "state": "random_state_string",
    "pkceChallenge": "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",
    "expiresAt": "2026-03-01T11:00:00",
    "userId": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
    "createdAt": "2026-03-01T10:45:00",
    "updatedAt": "2026-03-01T10:45:00"
  }
]
```

### `GET /api/auth-sessions/{id}`

Returns a single auth session by UUID.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The session's unique identifier |

**Response:** `200 OK` -- AuthSession object.

**Error:** `404 Not Found` if the session does not exist.

### `POST /api/auth-sessions`

Creates a new auth session for an existing user.

**Request Body:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `redirectUri` | string | Yes | Where to redirect after authorization |
| `state` | string | Yes | CSRF protection state parameter |
| `pkceChallenge` | string | Yes | PKCE code challenge (S256 hash) |
| `expiresAt` | datetime | Yes | When this session expires (ISO 8601) |
| `userId` | UUID | Yes | ID of the user initiating the session |

**Example:**

```json
{
  "redirectUri": "https://myapp.com/callback",
  "state": "random_state_string",
  "pkceChallenge": "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",
  "expiresAt": "2026-03-01T11:00:00",
  "userId": "7c9e6679-7425-40de-944b-e07fc1f90ae7"
}
```

**Response:** `201 Created` -- The created auth session object.

**Error:** `404 Not Found` if the referenced `userId` does not exist.

### `PUT /api/auth-sessions/{id}`

Updates an existing auth session.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The session's unique identifier |

**Request Body:** Same fields as `POST /api/auth-sessions`.

**Response:** `200 OK` -- The updated auth session object.

### `DELETE /api/auth-sessions/{id}`

Deletes an auth session and its associated challenges (cascade).

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The session's unique identifier |

**Response:** `204 No Content`

---

## Auth Challenges

Auth challenges represent OTP verification attempts tied to an auth session.

### `GET /api/auth-challenges`

Returns all auth challenges.

**Response:** `200 OK`

```json
[
  {
    "id": "b1234567-89ab-cdef-0123-456789abcdef",
    "phone": "+1234567890",
    "channel": "sms",
    "otpHash": "$2a$10$hashedOtpValue",
    "status": "pending",
    "expiresAt": "2026-03-01T10:50:00",
    "attempts": 0,
    "sessionId": "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11",
    "createdAt": "2026-03-01T10:45:00",
    "updatedAt": "2026-03-01T10:45:00"
  }
]
```

### `GET /api/auth-challenges/{id}`

Returns a single auth challenge by UUID.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The challenge's unique identifier |

**Response:** `200 OK` -- AuthChallenge object.

**Error:** `404 Not Found` if the challenge does not exist.

### `POST /api/auth-challenges`

Creates a new OTP challenge for an existing auth session.

**Request Body:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `phone` | string | Yes | Phone number to send the OTP to |
| `channel` | string | Yes | Delivery channel (e.g., `sms`, `whatsapp`) |
| `otpHash` | string | Yes | Hashed OTP value |
| `status` | string | Yes | Challenge status (e.g., `pending`, `verified`, `expired`) |
| `expiresAt` | datetime | Yes | When this challenge expires (ISO 8601) |
| `sessionId` | UUID | Yes | ID of the parent auth session |

**Example:**

```json
{
  "phone": "+1234567890",
  "channel": "sms",
  "otpHash": "$2a$10$hashedOtpValue",
  "status": "pending",
  "expiresAt": "2026-03-01T10:50:00",
  "sessionId": "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11"
}
```

**Response:** `201 Created` -- The created auth challenge object.

**Error:** `404 Not Found` if the referenced `sessionId` does not exist.

### `PUT /api/auth-challenges/{id}`

Updates an existing auth challenge.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The challenge's unique identifier |

**Request Body:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `phone` | string | Yes | Phone number |
| `channel` | string | Yes | Delivery channel |
| `otpHash` | string | Yes | Hashed OTP value |
| `status` | string | Yes | Challenge status |
| `expiresAt` | datetime | Yes | Expiration timestamp |
| `attempts` | integer | Yes | Number of verification attempts made |
| `sessionId` | UUID | Yes | ID of the parent auth session |

**Response:** `200 OK` -- The updated auth challenge object.

### `DELETE /api/auth-challenges/{id}`

Deletes an auth challenge.

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | UUID | The challenge's unique identifier |

**Response:** `204 No Content`
