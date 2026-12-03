

# Mini Cargo WMS

A simplified cargo warehouse management system (Spring Boot monolith): receiving, measuring, loading, trucks, balance, hand-over and Telegram notifications.

## Requirements

- Java 21
- PostgreSQL 14+
- Maven (or the included `./mvnw`)

## Database setup

Connect to PostgreSQL and execute:

```sql
CREATE USER cargo_user WITH PASSWORD 'your_password';
CREATE DATABASE cargo_db OWNER cargo_user;
```

## Configuration

Settings come from environment variables (see `.env.example`).

Required: `DB_PASSWORD`. Never commit real values.

## Run

```bash
DB_PASSWORD=your_password ./mvnw spring-boot:run
```

Health check: http://localhost:8080/actuator/health

Swagger UI: (added in step 3)

## Test users

| Username | Password | Role |
|---|---|---|
| admin | Admin123! | SUPER_ADMIN |

The default admin password is public. Change it for anything other than local use.

## API errors
Every error has the same JSON shape: `status`, `code`, `message`, `fieldErrors` (only
for validation errors), `path`, `timestamp` (UTC).

| Status | Code examples | When |
|---|---|---|
| 400 | VALIDATION_FAILED, MALFORMED_REQUEST, BAD_REQUEST | invalid input |
| 401 | UNAUTHORIZED | missing or bad login/token |
| 403 | ACCESS_DENIED | wrong role, or another warehouse's data |
| 404 | NOT_FOUND | the object does not exist |
| 409 | BUSINESS_RULE_VIOLATION, CONFLICT | rule broken (wrong status move, not enough balance, locks) |
| 500 | INTERNAL_ERROR | unexpected error (details only in the log) |

Swagger UI: http://localhost:8080/swagger-ui.html

## Assumptions

- All timestamps are stored and returned in UTC.
- Routes are directed: Tashkent → Moscow and Moscow → Tashkent are different routes, each pair of warehouses has at most one route per direction.
- Every client also has a user account (role CLIENT); the username is the lowercase client code (for example `c-1001`).
- Usernames are lowercase only.
- Client codes come from a database sequence; gaps are possible, duplicates are not.
- A client's phone number is not unique.
- A client asking for another client's data gets 404 (we do not reveal that it exists);
  a manager of another warehouse gets 403.
