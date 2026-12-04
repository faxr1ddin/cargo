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

Health check: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## Test users

| Username | Password | Role |
|---|---|---|
| admin | Admin123! | SUPER_ADMIN |

The default admin password is public. Change it for anything other than local use.

## API errors

Every error has the same JSON shape: `status`, `code`, `message`, `fieldErrors` (only for validation errors), `path`, `timestamp` (UTC).

| Status | Code examples | When |
|---|---|---|
| 400 | VALIDATION_FAILED, MALFORMED_REQUEST, BAD_REQUEST | Invalid input |
| 401 | UNAUTHORIZED | Missing or bad login/token |
| 403 | ACCESS_DENIED | Wrong role, or another warehouse's data |
| 404 | NOT_FOUND | The object does not exist |
| 409 | BUSINESS_RULE_VIOLATION, CONFLICT | Rule broken (wrong status move, not enough balance, locks) |
| 500 | INTERNAL_ERROR | Unexpected error (details only in the log) |

## Users (SUPER_ADMIN only)

- `POST /api/users` creates a MANAGER (requires at least one active warehouse) or a CASHIER.
- `GET /api/users` retrieves the users list.
- `GET /api/users/{id}` retrieves a user by ID.
- `PUT /api/users/{id}/warehouses` updates a manager's warehouse assignments.
- `POST /api/users/{id}/block` blocks a user.
- `POST /api/users/{id}/unblock` unblocks a user.

## Reference data
- Countries, warehouses, routes and tariffs: SUPER_ADMIN writes, staff (SUPER_ADMIN, MANAGER, CASHIER) reads.
- Nothing is deleted: warehouses and routes are deactivated.
- 
## Assumptions

- All timestamps are stored and returned in UTC.
- Routes are directed: Tashkent → Moscow and Moscow → Tashkent are different routes, each pair of warehouses has at most one route per direction.
- Every client also has a user account (role CLIENT); the username is the lowercase client code (for example `c-1001`).
- Usernames are lowercase only.
- Client codes come from a database sequence; gaps are possible, duplicates are not.
- A client's phone number is not unique.
- A client asking for another client's data gets 404 (we do not reveal that it exists); a manager of another warehouse gets 403.
- Only MANAGER and CASHIER accounts are created through `/api/users`. Clients are created through client registration; the only SUPER_ADMIN is the seeded one.
- A manager needs at least one active warehouse. Inactive warehouses cannot be newly assigned; existing assignments remain.
- A SUPER_ADMIN cannot block themselves. Blocking applies immediately to existing tokens.
- Users can be sorted only by `id`, `username`, `fullName`, `role`, `blocked` and `createdAt`.
- - There are no DELETE endpoints. A warehouse cannot be deactivated while it has active routes;
    a route cannot be activated while one of its warehouses is inactive.
- Routes are directed and unique per (from, to) pair. The currency of a route cannot be changed.
- Tariffs are immutable. Creating a tariff makes it the active one and keeps the old tariff as history.
  A route without an active tariff cannot be used to measure cargo.
- Inactive warehouses and routes cannot be used for new clients or cargo (enforced from steps 7 and 9).