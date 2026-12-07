# Mini Cargo WMS

A warehouse management system built with **Spring Boot** and **PostgreSQL**. It manages cargo receiving, measuring, loading, transportation, warehouse balances, handovers, and Telegram notifications.

## Tech Stack

- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- Spring Security + JWT
- PostgreSQL 14+
- Flyway
- Maven

## Requirements

- Java 21
- PostgreSQL 14 or later
- Maven (or the included Maven Wrapper)

## Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd cargo
```

### 2. Create the database

Connect to PostgreSQL and execute:

```sql
CREATE USER cargo_user WITH PASSWORD 'your_password';
CREATE DATABASE cargo_db OWNER cargo_user;
```

### 3. Configure environment variables

Application settings are provided through environment variables. See `.env.example` for the required configuration.

Required:

- `DB_PASSWORD`

Never commit real credentials, JWT secrets, or other sensitive configuration.

### 4. Run the application

```bash
DB_PASSWORD=your_password ./mvnw spring-boot:run
```

The application starts on port `8080` by default.

## Useful URLs

| Resource | URL |
|---|---|
| Health check | http://localhost:8080/actuator/health |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI specification | http://localhost:8080/v3/api-docs |

## Main Features

### User Management

All user administration endpoints are restricted to `SUPER_ADMIN`.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create a manager or cashier |
| GET | `/api/users` | List users |
| GET | `/api/users/{id}` | Get user details |
| PUT | `/api/users/{id}/warehouses` | Update manager warehouse assignments |
| POST | `/api/users/{id}/block` | Block a user |
| POST | `/api/users/{id}/unblock` | Unblock a user |

A manager must be assigned at least one active warehouse.

### Reference Data

The system manages:

- Countries
- Warehouses
- Routes
- Tariffs

`SUPER_ADMIN` manages reference data, while `SUPER_ADMIN`, `MANAGER`, and `CASHIER` can read it.

Warehouses and routes are deactivated instead of deleted.

### Client Management

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/clients` | Register a client |
| GET | `/api/clients` | List clients (staff) |
| GET | `/api/clients/by-code/{code}` | Find a client by code (staff) |
| GET | `/api/clients/me` | Get the authenticated client's profile |

Client registration is available to `SUPER_ADMIN` and `MANAGER`.

Each client receives:
- A unique client code (e.g. `C-1001`)
- A login account with the `CLIENT` role
- A temporary password, returned only once

The client uses the lowercase client code (e.g. `c-1001`) as their username.

## Tracking Numbers

Tracking numbers identify individual cargo records.

**Format:** `LBM-ddMMyy-NNNN-C`

Example: `LBM-031226-0007-9`

| Part | Description |
|---|---|
| `LBM` | Tracking number prefix |
| `ddMMyy` | UTC date |
| `NNNN` | Daily sequential counter, starting from `0001` |
| `C` | Luhn check digit |

### Generation Rules

- Tracking numbers use the UTC date.
- The daily counter resets at `00:00 UTC` (05:00 in Tashkent).
- A maximum of 9,999 tracking numbers can be generated per day.
- The counter is updated within the same database transaction as cargo receiving.
- If receiving fails, the counter increment is rolled back, so no tracking number is consumed.
- Simultaneous receiving requests are serialized while reserving the next counter value.

### Validation Rules

- Every input containing a tracking number is validated before any database lookup.
- Validation checks both the required format and the Luhn check digit.
- Invalid tracking numbers return `400 BAD_REQUEST` with the message `Invalid tracking number`.
- Tracking numbers are accepted case-insensitively.
- Leading and trailing spaces are ignored.
- Tracking numbers are stored in uppercase.

## Business Rules

- Routes are directional. Tashkent → Moscow and Moscow → Tashkent are separate routes.
- Each warehouse pair can have only one route per direction.
- Route currency cannot be changed after creation.
- Routes and warehouses cannot be deleted.
- A warehouse cannot be deactivated while it has active routes.
- A route cannot be activated if either warehouse is inactive.
- Inactive warehouses and routes cannot be used for new clients or cargo.
- Tariffs are immutable. Creating a new tariff makes it active while preserving previous tariffs as history.
- A route without an active tariff cannot be used to measure cargo.
- A manager can register clients only for routes starting at one of their assigned warehouses.
- A `SUPER_ADMIN` can register clients for any active route.
- A client's route cannot be changed after registration.
- Client codes are unique and generated from a database sequence. Gaps are possible.
- Phone numbers are stored in `+digits` format and are not unique.
- Usernames must be lowercase.
- A manager must have at least one active warehouse assigned. Inactive warehouses cannot be newly assigned.
- A `SUPER_ADMIN` cannot block their own account.
- Blocking a user immediately invalidates their existing authentication tokens.
- Clients cannot access another client's records. Such requests return `404 NOT_FOUND`.
- Managers cannot access data belonging to warehouses outside their assignments.

## API Error Format

All API errors use a consistent JSON structure:

```json
{
  "status": 400,
  "code": "VALIDATION_FAILED",
  "message": "Invalid request",
  "fieldErrors": {},
  "path": "/api/example",
  "timestamp": "2026-12-07T10:00:00Z"
}
```

`fieldErrors` is included only for validation errors.

| HTTP Status | Error Codes | Description |
|---|---|---|
| 400 | `VALIDATION_FAILED`, `MALFORMED_REQUEST`, `BAD_REQUEST` | Invalid request |
| 401 | `UNAUTHORIZED` | Missing or invalid authentication |
| 403 | `ACCESS_DENIED` | Insufficient permissions |
| 404 | `NOT_FOUND` | Resource not found |
| 409 | `BUSINESS_RULE_VIOLATION`, `CONFLICT` | Business rule violation or conflict |
| 500 | `INTERNAL_ERROR` | Unexpected server error |

## Development Notes

- All timestamps are stored and returned in UTC.
- Database schema changes are managed through Flyway migrations.
- Hibernate uses schema validation rather than automatic schema generation.
- Sensitive configuration must be supplied through environment variables.
- The default seeded admin account is intended for local development only. Change its credentials before using the application in any shared or production environment.
