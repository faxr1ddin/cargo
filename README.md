# Mini Cargo WMS

A simplified warehouse management system for a cargo company (Spring Boot monolith).
Clients bring boxes to an origin warehouse; managers receive and measure them, the price is calculated
from the tariff of the route, boxes are loaded onto trucks, travel to the destination warehouse and are
handed over after payment.

## Technology

Java 21, Spring Boot, Spring Data JPA, Spring Security (JWT), PostgreSQL, Flyway, MapStruct, springdoc (Swagger UI),
Maven.

## Requirements

- Java 21
- PostgreSQL 14 or newer, running locally
- Maven (the project includes `./mvnw`)

## Database setup

Create the database and a dedicated user (run as the `postgres` user):

```sql
CREATE USER cargo_user WITH PASSWORD 'your_password';
CREATE DATABASE cargo_db OWNER cargo_user;
```

The schema and the seed data are created automatically on the first start by Flyway (`src/main/resources/db/migration`).
`ddl-auto` is `validate`: Hibernate never changes the schema.

If the start fails with "permission denied to create extension pgcrypto" (migration V2 uses it to hash the
seeded admin password), run this once as the `postgres` user and start again:

```sql
\c cargo_db
CREATE EXTENSION pgcrypto;
```

To reset the database during development: stop the application, then
`DROP DATABASE cargo_db; CREATE DATABASE cargo_db OWNER cargo_user;`.

## Configuration

Settings are read from environment variables (see `.env.example`). Real values are never committed.

| Variable                 | Required | Default                                     | Meaning                                                               |
|--------------------------|----------|---------------------------------------------|-----------------------------------------------------------------------|
| `DB_PASSWORD`            | yes      | -                                           | password of the database user                                         |
| `JWT_SECRET`             | yes      | -                                           | Base64 secret, at least 32 bytes. Generate: `openssl rand -base64 32` |
| `DB_URL`                 | no       | `jdbc:postgresql://localhost:5432/cargo_db` | JDBC URL                                                              |
| `DB_USERNAME`            | no       | `cargo_user`                                | database user                                                         |
| `SPRING_PROFILES_ACTIVE` | no       | `dev`                                       | `dev` shows SQL and debug logs, `prod` is quiet                       |

## Run

```bash
DB_PASSWORD=your_password JWT_SECRET=your_secret ./mvnw spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health check: http://localhost:8080/actuator/health

Everything can be called and tested from Swagger UI.

## Test users and seed data

| Username | Password    | Role        |
|----------|-------------|-------------|
| `admin`  | `Admin123!` | SUPER_ADMIN |

The default admin password is public. Change it for anything other than local use.

Managers and cashiers are created by the admin (`POST /api/users`). Clients are registered by a manager or
admin (`POST /api/clients`); the response contains the client code and a temporary password, shown once.
The client logs in with the lowercase client code (for example `c-1001`) as the username.

Seed data: roles, the admin, countries Uzbekistan and Russia, warehouses "Tashkent Warehouse" (id 1) and
"Moscow Warehouse" (id 2), the route Tashkent to Moscow (USD) and its tariff (3.50 per kg, minimum billable
weight 0.50 kg, volumetric divisor 5000).

## Logging in (Swagger)

1. Open Swagger UI.
2. `POST /api/auth/login` with `admin` / `Admin123!`.
3. Copy `accessToken`, click **Authorize**, paste only the token and confirm.

## Quick demo setup

1. As admin, `POST /api/users`: a MANAGER with `warehouseIds [1]` (Tashkent), a MANAGER with `warehouseIds [2]`
   (Moscow) and a CASHIER.
2. `POST /api/clients` with full name, phone and `routeId` 1. Note the client code.
3. As the Tashkent manager, `POST /api/shipments` with the client code and the number of boxes.
4. `POST /api/boxes/{trackingNumber}/measure` for each box.

## Roles and endpoints

| Area       | Endpoint                                                                                                                                                   | Who                                          |
|------------|------------------------------------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------|
| Auth       | `POST /api/auth/login`, `GET /api/auth/me`                                                                                                                 | everyone / logged in                         |
| Users      | `POST /api/users`, `GET /api/users`, `GET /api/users/{id}`, `PUT /api/users/{id}/warehouses`, `POST /api/users/{id}/block`, `POST /api/users/{id}/unblock` | SUPER_ADMIN                                  |
| Countries  | `GET /api/countries` / `POST /api/countries`                                                                                                               | staff / SUPER_ADMIN                          |
| Warehouses | `GET /api/warehouses`, `GET /api/warehouses/{id}` / `POST`, `PUT /{id}`, `POST /{id}/activate`, `POST /{id}/deactivate`                                    | staff / SUPER_ADMIN                          |
| Routes     | `GET /api/routes`, `GET /api/routes/{id}` / `POST`, `POST /{id}/activate`, `POST /{id}/deactivate`                                                         | staff / SUPER_ADMIN                          |
| Tariffs    | `GET /api/routes/{routeId}/tariffs` / `POST /api/routes/{routeId}/tariffs`                                                                                 | staff / SUPER_ADMIN                          |
| Clients    | `POST /api/clients`                                                                                                                                        | SUPER_ADMIN, MANAGER                         |
|            | `GET /api/clients`, `GET /api/clients/by-code/{code}`                                                                                                      | staff                                        |
|            | `GET /api/clients/me`                                                                                                                                      | CLIENT                                       |
|            | `GET /api/clients/{id}`                                                                                                                                    | staff, or the client themselves              |
| Shipments  | `POST /api/shipments`                                                                                                                                      | MANAGER of the origin warehouse, SUPER_ADMIN |
|            | `GET /api/shipments/{id}`, `GET /api/shipments/{id}/history`                                                                                               | staff, or the owner client                   |
| Boxes      | `POST /api/boxes/{trackingNumber}/measure`, `POST /api/boxes/{trackingNumber}/delete`                                                                      | MANAGER of the box's warehouse, SUPER_ADMIN  |
|            | `GET /api/boxes/{trackingNumber}`, `GET /api/boxes/{trackingNumber}/history`                                                                               | staff, or the owner client                   |

Staff = SUPER_ADMIN, MANAGER, CASHIER. A wrong role answers 403, a missing or bad login answers 401.

## Business rules

### Tracking numbers

Format `LBM-ddMMyy-NNNN-C`, for example `LBM-031226-0007-9`: the date of receiving, a counter that starts
from 0001 every day, and a check digit calculated with the Luhn (Mod 10) algorithm over the date and counter
digits. The counter is increased with one atomic SQL statement (`INSERT ... ON CONFLICT DO UPDATE`), so
numbers are unique even when two managers receive at the same moment. Every input that contains a tracking
number is checked (format and check digit) before any database search and answers 400 "Invalid tracking number".

### Price

- Volumetric weight = length x width x height / divisor (of the route's tariff).
- Billable weight = the largest of the real weight, the volumetric weight and the tariff minimum, rounded up to a
  multiple of 0.05 kg (12.31 becomes 12.35, 12.35 stays 12.35).
- Amount = billable weight x price per kg, in the currency of the route, rounded HALF_UP to 2 decimals.
- BigDecimal is used for all weight and money calculations.
- The price is frozen on the box at the moment of measuring (rate, tariff, currency, weights, amount).
  A later tariff change does not change it.

### Box statuses

| From                         | Allowed to                            |
|------------------------------|---------------------------------------|
| RECEIVED                     | MEASURED, DELETED                     |
| MEASURED                     | LOADING, DELETED                      |
| LOADING                      | MEASURED (taken off), LOADED          |
| LOADED                       | CUSTOMS, DELAYED, IN_TRANSIT, ARRIVED |
| CUSTOMS, DELAYED, IN_TRANSIT | each other, ARRIVED                   |
| ARRIVED                      | DELIVERED_TO_CLIENT                   |
| DELIVERED_TO_CLIENT, DELETED | nothing                               |

The allowed moves are defined in the `BoxStatus` enum. Any other move is refused with 409, for example
"Cannot move box LBM-... from RECEIVED to LOADED".

Deleting a box is a soft delete with a required reason, only for RECEIVED or MEASURED boxes. The box stays in
the database and in the history, and is hidden from shipment lists.

### History

Every status change of every box is saved: box, from status, to status, who, when, comment or reason. The
first row of a box (receiving) has no "from" status. History rows are never changed or deleted (the
repository has no update or delete methods, and a database trigger refuses them). Staff see the history of a
box and of a shipment; a client sees only the history of their own boxes and shipments.

## API errors

Every error has the same JSON shape: `status`, `code`, `message`, `fieldErrors` (only for validation errors),
`path`, `timestamp` (UTC).

| Status | Code examples                                                              | When                                                       |
|--------|----------------------------------------------------------------------------|------------------------------------------------------------|
| 400    | VALIDATION_FAILED, MALFORMED_REQUEST, BAD_REQUEST, INVALID_TRACKING_NUMBER | invalid input                                              |
| 401    | UNAUTHORIZED                                                               | missing or bad login or token                              |
| 403    | ACCESS_DENIED, USER_BLOCKED                                                | wrong role, another warehouse's data, blocked user         |
| 404    | NOT_FOUND                                                                  | the object does not exist (also for another client's data) |
| 409    | BUSINESS_RULE_VIOLATION, CONFLICT, INVALID_STATUS_TRANSITION               | a rule is broken (wrong status move, duplicates, locks)    |
| 500    | INTERNAL_ERROR                                                             | unexpected error (details only in the log)                 |

## Tests

Unit tests (no database needed): tracking numbers (generation and check digit), price calculation, box status
moves. Run:
`./mvnw -Dtest='LuhnTest,TrackingNumbersTest,DailyTrackingNumberGeneratorTest,StandardPriceCalculatorTest,BoxStatusTest' test`

## Assumptions

Where the specification leaves a decision open, this is what was decided.

**Users and login**

- Usernames are lowercase only. Login lowercases the input.
- Tokens are valid for 120 minutes. The role and the blocked flag are read from the database on every request,
  so blocking a user or changing a role takes effect immediately. A blocked user gets 403 USER_BLOCKED on
  login and 401 with an old token.
- Only MANAGER and CASHIER accounts are created through `/api/users`; the only SUPER_ADMIN is the seeded one.
  A manager needs at least one active warehouse, and inactive warehouses cannot be newly assigned.
  A SUPER_ADMIN cannot block themselves.
- Every client also has a user account (role CLIENT). The username is the lowercase client code; the temporary
  password is shown once at registration and stored hashed. There is no password change in this version.
- A client asking for another client's data gets 404; a manager of another warehouse gets 403.

**Reference data**

- There are no DELETE endpoints: warehouses and routes are deactivated. A warehouse cannot be deactivated while
  it has active routes; a route cannot be activated while one of its warehouses is inactive.
- Routes are directed: Tashkent to Moscow and Moscow to Tashkent are different routes, each pair has at most one
  route per direction. The currency of a route cannot be changed.
- Tariffs are immutable. Creating a tariff makes it the active one and keeps the old one as history. A route
  without an active tariff cannot be used for measuring.
- Inactive warehouses and routes cannot be used for new clients or cargo.
- Reference data can be read by staff; only SUPER_ADMIN changes it.

**Clients**

- Client codes come from a database sequence: unique, never changed, gaps are possible.
- A MANAGER can register clients only for routes that start in one of their warehouses; a SUPER_ADMIN for any
  route. The route must be active and cannot be changed afterwards.
- Phone numbers are stored as `+digits` and are not unique.

**Receiving and tracking numbers**

- A shipment is received on the client's route; the manager must work in the route's origin warehouse and the
  route must be active. Clients that are blocked can still have cargo received.
- The date in a tracking number is the UTC date; the counter restarts at 00:00 UTC. At most 9999 numbers per day.
  The counter is updated in the same transaction as the receiving, so failed receivings leave no gaps.
- Tracking numbers are accepted in any case and with surrounding spaces, and stored in uppercase.
- Boxes keep their current warehouse: the origin when received, empty while on the road, the destination after
  arrival.
- Boxes use optimistic locking: two simultaneous changes of one box result in a 409 for one of them.
- Every status change goes through one service, which validates the move and writes the history row.
- Events are published for received and fully measured shipments (used by the Telegram notifications).

**Measuring**

- Rounding to 0.05 kg is done on exact values (whole steps of 0.05 kg). The stored volumetric weight is for
  information; billing uses the exact value.
- A box can be (re)measured only in status RECEIVED or MEASURED (in the warehouse, not loaded). A re-measure uses
  the current active tariff and adds a row to the box history.
- Limits: weight up to 1000 kg (3 decimals), each side up to 400 cm (2 decimals).

**Shipment status**

- It is calculated from the boxes, not stored, so it can never disagree with them. Deleted boxes are ignored:
  all boxes in the same status means that status; some delivered and some not means PARTLY_DELIVERED;
  otherwise MIXED; no boxes left means DELETED.

- Shipment status is calculated from its boxes, not stored, so it can never disagree with them.
  Deleted boxes are ignored: all the same status = that status; some delivered = PARTLY_DELIVERED;
  otherwise MIXED; no boxes left = DELETED.