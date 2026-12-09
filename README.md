# Mini Cargo WMS

A simplified warehouse management system for a cargo company (Spring Boot monolith).
Clients bring boxes to an origin warehouse (for example Tashkent). Managers receive and measure them, the price
is calculated from the tariff of the route, boxes are loaded onto a truck that drives to the destination
warehouse (for example Moscow), and the client gets the cargo after payment. The client is told about every
important step in a Telegram bot.

## Technology

Java 21, Spring Boot, Spring Data JPA, Spring Security (JWT), PostgreSQL, Flyway, MapStruct, springdoc
(Swagger UI), Telegram Bot API (long polling), Maven.

## Requirements

- Java 21
- PostgreSQL 14 or newer, running locally
- Maven (the project includes `./mvnw`)
- A Telegram bot token from @BotFather (optional: without it everything works except the bot)

## Database setup

Create the database and a dedicated user (run as a PostgreSQL superuser):

```sql
CREATE USER cargo_user WITH PASSWORD 'your_password';
CREATE DATABASE cargo_db OWNER cargo_user;
```

The schema and the seed data are created automatically on the first start by Flyway
(`src/main/resources/db/migration`). `ddl-auto` is `validate`: Hibernate never changes the schema.

If the start fails with "permission denied to create extension pgcrypto" (migration V2 uses it to hash the
seeded admin password), run this once as a superuser and start again:

```sql
\c cargo_db
CREATE EXTENSION pgcrypto;
```

To reset the database during development: stop the application, then
`DROP DATABASE cargo_db; CREATE DATABASE cargo_db OWNER cargo_user;`.

## Configuration

Settings are read from environment variables (see `.env.example`). Real values are never committed.

| Variable | Required | Default | Meaning |
|---|---|---|---|
| `DB_PASSWORD` | yes | - | password of the database user |
| `JWT_SECRET` | yes | - | Base64 secret, at least 32 bytes. Generate: `openssl rand -base64 32` |
| `TELEGRAM_BOT_TOKEN` | no | empty | token of the Telegram bot. Without it the bot is off and everything else works |
| `DB_URL` | no | `jdbc:postgresql://localhost:5432/cargo_db` | JDBC URL |
| `DB_USERNAME` | no | `cargo_user` | database user |
| `SPRING_PROFILES_ACTIVE` | no | `dev` | `dev` shows SQL and debug logs, `prod` is quiet |

The server port is set in `application.yml` (`server.port`, currently 8081).

## Run

```bash
DB_PASSWORD=your_password JWT_SECRET=your_secret TELEGRAM_BOT_TOKEN=your_token ./mvnw spring-boot:run
```

- Swagger UI: http://localhost:8081/swagger-ui.html
- Health check: http://localhost:8081/actuator/health

Everything can be called and tested from Swagger UI, including the login.

## Test users and seed data

| Username | Password | Role |
|---|---|---|
| `admin` | `Admin123!` | SUPER_ADMIN |

The default admin password is public. Change it for anything other than local use.

Managers and cashiers are created by the admin (`POST /api/users`). Clients are registered by a manager or admin
(`POST /api/clients`); the response contains the client code and a temporary password, shown once. The client
logs in with the lowercase client code (for example `c-1001`) as the username.

Seed data: roles, the admin, countries Uzbekistan and Russia, warehouses "Tashkent Warehouse" (id 1) and
"Moscow Warehouse" (id 2), the route Tashkent to Moscow (id 1, USD) and its tariff (3.50 per kg, minimum billable
weight 0.50 kg, volumetric divisor 5000).

## Logging in (Swagger)

1. Open Swagger UI.
2. `POST /api/auth/login` with `admin` / `Admin123!`.
3. Copy `accessToken`, click **Authorize**, paste only the token and confirm.

## Demo scenario

1. As admin, `POST /api/users`: a MANAGER with `warehouseIds [1]` (Tashkent), a MANAGER with `warehouseIds [2]`
   (Moscow) and a CASHIER.
2. `POST /api/clients` with full name, phone and `routeId` 1. Note the client code. In Telegram, open the bot and
   send `/start`, then the client code and phone, for example `C-1001 +998901234567`.
3. As the Tashkent manager, `POST /api/shipments` (3 boxes), then `POST /api/boxes/{trackingNumber}/measure` for
   each box. The client gets "received" and, after the last box, one message with the total price.
4. `POST /api/trucks`, load the boxes (`POST /api/trucks/{id}/boxes`), take one off
   (`DELETE /api/trucks/{id}/boxes/{trackingNumber}`) and load it again, then `POST /api/trucks/{id}/depart`.
5. `POST /api/trucks/{id}/road-status`: `CUSTOMS`, then `DELAYED` (with a reason), then `IN_TRANSIT`.
6. As the Moscow manager, `POST /api/trucks/{id}/arrive`.
7. As the cashier, `POST /api/top-ups`. As the Moscow manager, `POST /api/shipments/{id}/hand-over`.
8. `GET /api/boxes/{trackingNumber}/history` and `GET /api/shipments/{id}/history` show the whole story.

## Roles and endpoints

| Area | Endpoint | Who |
|---|---|---|
| Auth | `POST /api/auth/login` / `GET /api/auth/me` | everyone / logged in |
| Users | `POST /api/users`, `GET /api/users`, `GET /api/users/{id}`, `PUT /api/users/{id}/warehouses`, `POST /api/users/{id}/block`, `POST /api/users/{id}/unblock` | SUPER_ADMIN |
| Countries | `GET /api/countries` / `POST /api/countries` | staff / SUPER_ADMIN |
| Warehouses | `GET /api/warehouses`, `GET /api/warehouses/{id}` / `POST`, `PUT /{id}`, `POST /{id}/activate`, `POST /{id}/deactivate` | staff / SUPER_ADMIN |
| Routes | `GET /api/routes`, `GET /api/routes/{id}` / `POST`, `POST /{id}/activate`, `POST /{id}/deactivate` | staff / SUPER_ADMIN |
| Tariffs | `GET /api/routes/{routeId}/tariffs` / `POST /api/routes/{routeId}/tariffs` | staff / SUPER_ADMIN |
| Clients | `POST /api/clients` | SUPER_ADMIN, MANAGER |
| | `GET /api/clients`, `GET /api/clients/by-code/{code}` | staff |
| | `GET /api/clients/me` | CLIENT |
| | `GET /api/clients/{id}` | staff, or the client themselves |
| Shipments | `POST /api/shipments` | MANAGER of the origin warehouse, SUPER_ADMIN |
| | `GET /api/shipments/{id}`, `GET /api/shipments/{id}/history` | staff, or the owner client |
| | `POST /api/shipments/{id}/hand-over` | MANAGER of the destination warehouse, SUPER_ADMIN |
| Boxes | `POST /api/boxes/{trackingNumber}/measure`, `POST /api/boxes/{trackingNumber}/delete` | MANAGER of the box's warehouse, SUPER_ADMIN |
| | `GET /api/boxes/{trackingNumber}`, `GET /api/boxes/{trackingNumber}/history` | staff, or the owner client |
| Trucks | `POST /api/trucks` | MANAGER of the origin warehouse, SUPER_ADMIN |
| | `GET /api/trucks/{id}` | staff |
| | `POST /api/trucks/{id}/boxes`, `POST /api/trucks/{id}/shipments/{shipmentId}`, `DELETE /api/trucks/{id}/boxes/{trackingNumber}`, `POST /api/trucks/{id}/depart` | MANAGER of the origin warehouse, SUPER_ADMIN |
| | `POST /api/trucks/{id}/road-status` | MANAGER, SUPER_ADMIN |
| | `POST /api/trucks/{id}/arrive` | MANAGER of the destination warehouse, SUPER_ADMIN |
| Balance | `POST /api/top-ups` | CASHIER, SUPER_ADMIN |
| | `GET /api/clients/{id}/account`, `GET /api/clients/{id}/transactions` | CASHIER, SUPER_ADMIN, or the client themselves |

Staff = SUPER_ADMIN, MANAGER, CASHIER. A wrong role answers 403, a missing or bad login answers 401.

## Business rules

### Tracking numbers

Format `LBM-ddMMyy-NNNN-C`, for example `LBM-031226-0007-9`: the date of receiving, a counter that starts from 0001
every day, and a check digit calculated with the Luhn (Mod 10) algorithm over the date and counter digits. The
counter is increased with one atomic SQL statement (`INSERT ... ON CONFLICT DO UPDATE`, through `JdbcTemplate`), so
numbers are unique even when two managers receive at the same moment. Every input that contains a tracking number is
checked (format and check digit) before any database search and answers 400 "Invalid tracking number".

### Price

- Volumetric weight = length x width x height / divisor (of the route's tariff).
- Billable weight = the largest of the real weight, the volumetric weight and the tariff minimum, rounded up to a
  multiple of 0.05 kg (12.31 becomes 12.35, 12.35 stays 12.35).
- Amount = billable weight x price per kg, in the currency of the route, rounded HALF_UP to 2 decimals.
- BigDecimal is used for all weight and money calculations.
- The price is frozen on the box at the moment of measuring (rate, tariff, currency, weights, amount). A later
  tariff change does not change it.

### Box statuses

| From | Allowed to |
|---|---|
| RECEIVED | MEASURED, DELETED |
| MEASURED | LOADING, DELETED |
| LOADING | MEASURED (taken off), LOADED |
| LOADED | CUSTOMS, DELAYED, IN_TRANSIT, ARRIVED |
| CUSTOMS, DELAYED, IN_TRANSIT | each other, ARRIVED |
| ARRIVED | DELIVERED_TO_CLIENT |
| DELIVERED_TO_CLIENT, DELETED | nothing |

The allowed moves are defined in the `BoxStatus` enum. Any other move is refused with 409, for example
"Cannot move box LBM-... from RECEIVED to LOADED".

Deleting a box is a soft delete with a required reason, only for RECEIVED or MEASURED boxes. The box stays in the
database and in the history, and is hidden from shipment lists.

### History

Every status change of every box is saved: box, from status, to status, who, when, comment or reason, and the
truck if there is one. The first row of a box (receiving) has no "from" status. History rows are never changed or
deleted (the repository has no update or delete methods, and a database trigger refuses them). Staff see the
history of a box and of a shipment; a client sees only the history of their own boxes and shipments.

### Trucks and loading

A truck belongs to a route and is created by a manager of the route's origin warehouse (plate number, driver,
optional capacity in kg). Truck statuses: LOADING, LOADED, CUSTOMS, DELAYED, IN_TRANSIT, ARRIVED (the allowed
moves are in the `TruckStatus` enum). Only MEASURED boxes of the same route that are in the truck's origin
warehouse can be loaded, one by one (by tracking number) or a whole shipment. A loaded box has the status LOADING.
A box cannot be on two trucks (the box has one truck column). If the truck has a capacity, the total billable
weight on it must not exceed it. A box can be taken off before departure and becomes MEASURED again. The box
history records the truck.

### The trip of a truck

Depart is refused for an empty truck. The truck and all its boxes become LOADED, the departure time is saved, and
nothing can be added or removed any more. On the road a manager or admin sets the road status CUSTOMS, DELAYED
(a reason is required) or IN_TRANSIT, only after departure and before arrival; the status of all boxes follows the
truck. A manager of the destination warehouse confirms the arrival: the truck and boxes become ARRIVED and the
boxes are in stock at the destination warehouse. Loading, taking off, depart, road status and arrival all lock the
truck row, so two managers working on the same truck at the same time cannot break it.

### Balance and hand-over

Every client has a balance in the currency of their route. It is the sum of the client's transactions (TOP_UP adds,
CHARGE subtracts), so it always equals the transactions. Transactions are never edited or deleted (the code has no
update or delete). A cashier adds money with an amount above 0, a comment and a request id; sending the same
request again does not add the money twice.

A manager of the destination warehouse hands over a shipment: all its ARRIVED boxes become DELIVERED_TO_CLIENT and
their amount is charged from the balance in the same transaction. If the balance is too low, or the client is
blocked, the hand-over is refused and nothing changes. All changes of a client's money lock the client row, so two
hand-overs of the same client at the same time cannot charge more than the client has.

### Telegram bot

The bot runs inside the application and uses long polling (`getUpdates`).

- `/start`: the bot asks for the client code and the phone number. Send them in one message, for example
  `C-1001 +998901234567`. If they match a client, the chat is linked to that client.
- `/my`: lists the active shipments of the client with their status.

The client gets one message per shipment when: the cargo is received, all boxes are measured (with the total
price), the truck departs, the truck is delayed (with the reason), the truck arrives, and the cargo is handed over.
Sending is behind the `NotificationSender` interface (Telegram is one implementation). Messages are sent only after
the database transaction is committed, on another thread. If Telegram is down or the client has no linked chat, the
business operation still succeeds and the problem is only logged. The token is never written to the log.

## API errors

Every error has the same JSON shape: `status`, `code`, `message`, `fieldErrors` (only for validation errors),
`path`, `timestamp` (UTC).

| Status | Code examples | When |
|---|---|---|
| 400 | VALIDATION_FAILED, MALFORMED_REQUEST, BAD_REQUEST, INVALID_TRACKING_NUMBER | invalid input |
| 401 | UNAUTHORIZED | missing or bad login or token |
| 403 | ACCESS_DENIED, USER_BLOCKED | wrong role, another warehouse's data, blocked user |
| 404 | NOT_FOUND | the object does not exist (also for another client's data) |
| 409 | BUSINESS_RULE_VIOLATION, CONFLICT, INVALID_STATUS_TRANSITION | a rule is broken (wrong status move, not enough balance, duplicates, locks) |
| 500 | INTERNAL_ERROR | unexpected error (details only in the log) |

## Tests

Unit tests (no database needed): tracking numbers (generation and check digit), price calculation, box status
moves. Run: `./mvnw -Dtest='LuhnTest,TrackingNumbersTest,DailyTrackingNumberGeneratorTest,StandardPriceCalculatorTest,BoxStatusTest' test`

## Assumptions

Where the specification leaves a decision open, this is what was decided.

**Users and login**
- Usernames are lowercase only. Login lowercases the input.
- Tokens are valid for 120 minutes. The role and the blocked flag are read from the database on every request, so
  blocking a user or changing a role takes effect immediately. A blocked user gets 403 USER_BLOCKED on login and 401
  with an old token.
- Only MANAGER and CASHIER accounts are created through `/api/users`; the only SUPER_ADMIN is the seeded one. A
  manager needs at least one active warehouse, and inactive warehouses cannot be newly assigned. A SUPER_ADMIN
  cannot block themselves.
- Every client also has a user account (role CLIENT). The username is the lowercase client code; the temporary
  password is shown once at registration and stored hashed. There is no password change in this version.
- A client asking for another client's data gets 404; a manager of another warehouse gets 403.

**Reference data**
- There are no DELETE endpoints: warehouses and routes are deactivated. A warehouse cannot be deactivated while it
  has active routes; a route cannot be activated while one of its warehouses is inactive.
- Routes are directed: Tashkent to Moscow and Moscow to Tashkent are different routes, each pair has at most one
  route per direction. The currency of a route cannot be changed.
- Tariffs are immutable. Creating a tariff makes it the active one and keeps the old one as history. A route
  without an active tariff cannot be used for measuring.
- Inactive warehouses and routes cannot be used for new clients or cargo.
- Reference data can be read by staff; only SUPER_ADMIN changes it.

**Clients**
- Client codes come from a database sequence: unique, never changed, gaps are possible.
- A MANAGER can register clients only for routes that start in one of their warehouses; a SUPER_ADMIN for any route.
  The route must be active and cannot be changed afterwards.
- Phone numbers are stored as `+digits` and are not unique.

**Receiving, tracking numbers and measuring**
- A shipment is received on the client's route; the manager must work in the route's origin warehouse and the route
  must be active. Clients that are blocked can still have cargo received.
- The date in a tracking number is the UTC date; the counter restarts at 00:00 UTC. At most 9999 numbers per day.
  The counter is updated in the same transaction as the receiving, so failed receivings leave no gaps.
- Tracking numbers are accepted in any case and with surrounding spaces, and stored in uppercase.
- Boxes keep their current warehouse: the origin when received, empty while on the road, the destination after
  arrival, empty again after delivery.
- Boxes use optimistic locking: two simultaneous changes of one box result in a 409 for one of them.
- Every status change goes through one service, which validates the move and writes the history row.
- Rounding to 0.05 kg is done on exact values (whole steps of 0.05 kg). A box can be (re)measured only in status
  RECEIVED or MEASURED. A re-measure uses the current active tariff and adds a row to the box history.
- Limits: weight up to 1000 kg (3 decimals), each side up to 400 cm (2 decimals).

**Shipment status**
- It is calculated from the boxes, not stored, so it can never disagree with them. Deleted boxes are ignored: all
  boxes in the same status means that status; some delivered and some not means PARTLY_DELIVERED; otherwise MIXED;
  no boxes left means DELETED.

**Trucks and the trip**
- Loading a whole shipment is all or nothing: if one box cannot be loaded, none is, and the message lists the problems.
- Boxes can only be added or removed while the truck is LOADING.
- Depart is done by a manager of the origin warehouse. The road status can be set by any manager or the admin.
  Arrival is confirmed by a manager of the destination warehouse.

**Balance and hand-over**
- The balance is calculated from the transactions and not stored.
- A hand-over charges the boxes that are ARRIVED at that moment; boxes that have not arrived yet can be handed over
  later in another hand-over (the shipment status is then PARTLY_DELIVERED).
- A repeated top-up request (same request id and data) returns the first transaction with status 200. The same
  request id with other data is a 409. Delivered boxes leave the warehouse stock.
- Managers cannot see balances. Clients see only their own balance and transactions.

**Telegram**
- A chat can be linked to one client (database unique index). A client can link a new chat later, which replaces
  the old one. A wrong code or a wrong phone gets the same answer, so nobody can find out which client codes exist.
- "Active shipments" in `/my` are the shipments that are not fully delivered.
- The "fully measured" message is sent once, when the last box of the shipment is measured.