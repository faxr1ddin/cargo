# Mini Cargo WMS

A simplified cargo warehouse management system (Spring Boot monolith): receiving,
measuring, loading, trucks, balance, hand-over and Telegram notifications.

## Requirements
- Java 21
- PostgreSQL 14+
- Maven (or the included `./mvnw`)

## Database setup
    CREATE USER cargo_user WITH PASSWORD 'your_password';
    CREATE DATABASE cargo_db OWNER cargo_user;

## Configuration
Settings come from environment variables (see `.env.example`).
Required: `DB_PASSWORD`. Never commit real values.

## Run
    DB_PASSWORD=your_password ./mvnw spring-boot:run

Health check: http://localhost:8080/actuator/health
Swagger UI: (added in step 3)

## Test users
(added in step 2/4)

## Assumptions
- All timestamps are stored and returned in UTC.