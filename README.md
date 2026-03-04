# Match Service API

Spring Boot REST API for managing sports `Match` records and their `MatchOdds`.

## Design / Implementation Document

- See `DESIGN.md` for architecture, relationships, libraries/stack, and key best practices used in this project.

## Tech Stack

- Java 25
- Spring Boot 3.5.11
- Maven
- PostgreSQL (runtime DB)
- Spring Data JPA (Hibernate)
- Flyway (DB migrations)
- Jakarta Bean Validation
- MapStruct (compile-time mapping)
- Swagger / OpenAPI (springdoc)
- SLF4J + Logback (rolling logs + MDC `traceId`)
- Testing: JUnit 5, Mockito, Spring Boot Test, MockMvc (H2 for tests)

## Domain Model (Summary)

- `Match` (1) -> (*) `MatchOdds`
- `MatchOdds` has a DB uniqueness constraint on `(match_id, specifier)`
- Deleting a match deletes its odds (JPA cascade + DB `ON DELETE CASCADE` via FK)

## Prerequisites

- Java 25+
- Maven 3.9+
- PostgreSQL 16+ (or Docker)

## Getting Started

### 1. Start Services (Docker)

```bash
docker compose up -d --build
```

Starts PostgreSQL on port 5432 with database `matchdb` and credentials `postgres/postgres`, plus the API on `http://localhost:8888`.

### 2. Build and Run Locally (Optional)

```bash
mvn clean package
mvn spring-boot:run
```

If you run the app locally with Maven, it starts on `http://localhost:8080`.

## API Documentation

- Docker Compose Swagger UI: `http://localhost:8888/swagger-ui.html`
- Docker Compose OpenAPI spec: `http://localhost:8888/api-docs`
- Local Maven Swagger UI: `http://localhost:8080/swagger-ui.html`
- Local Maven OpenAPI spec: `http://localhost:8080/api-docs`

## API Endpoints

### Matches

| Method | URL                      | Description         | Status Code |
|--------|--------------------------|---------------------|-------------|
| POST   | `/api/v1/matches`        | Create a match      | 201         |
| GET    | `/api/v1/matches`        | Get all matches     | 200         |
| GET    | `/api/v1/matches/{id}`   | Get match by ID     | 200         |
| PUT    | `/api/v1/matches/{id}`   | Update a match      | 204         |
| DELETE | `/api/v1/matches/{id}`   | Delete a match      | 204         |

### Match Odds

| Method | URL                                        | Description              | Status Code |
|--------|--------------------------------------------|--------------------------|-------------|
| POST   | `/api/v1/matches/{matchId}/odds`           | Create odds for a match  | 201         |
| GET    | `/api/v1/matches/{matchId}/odds`           | Get all odds for a match | 200         |
| GET    | `/api/v1/matches/{matchId}/odds/{id}`      | Get odds by ID           | 200         |
| PUT    | `/api/v1/matches/{matchId}/odds/{id}`      | Update odds              | 204         |
| DELETE | `/api/v1/matches/{matchId}/odds/{id}`      | Delete odds              | 204         |

## API Semantics (Best Practices)

- POST returns `201 Created` + `Location` header.
- PUT and DELETE return `204 No Content` to decouple writes from reads.
- Validation is enforced via `@Valid` + Jakarta Bean Validation annotations.

## Example Requests

### Create a Match

```bash
# Docker Compose
BASE_URL=http://localhost:8888
# Local Maven run
# BASE_URL=http://localhost:8080

curl -X POST "$BASE_URL/api/v1/matches" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "OSFP-PAO",
    "matchDate": "2025-04-15",
    "matchTime": "18:00",
    "teamA": "OSFP",
    "teamB": "PAO",
    "sport": "FOOTBALL"
  }'
```

### Create Match Odds

```bash
curl -X POST "$BASE_URL/api/v1/matches/1/odds" \
  -H "Content-Type: application/json" \
  -d '{
    "specifier": "X",
    "odd": 1.50
  }'
```

## Design Decisions

- **Layered architecture**: Controller -> Service (interface + impl) -> Repository
- **CQRS-style naming**: `MatchCreateRequest`, `MatchResponse` (no "DTO" suffix)
- **MapStruct** for object mapping (compile-time, type-safe)
- **Interface projections** for optimized read queries
- **RFC 9457 ProblemDetail** for consistent error responses
- **PUT returns 204** (no body) to decouple write from read semantics
- **Cascade delete**: deleting a Match cascades to its MatchOdds
- **Unique constraint** on `(match_id, specifier)` prevents duplicate odds

## Logging

- SLF4J + Logback with structured logging
- Console + rolling file output to `./logs/match-service.log`
- Rolling policy: daily rotation, 30-day retention, 20GB cap
- TraceId correlation via MDC (`X-Trace-Id` response header)

## Error Handling

All errors return RFC 9457 `ProblemDetail` responses:

| Status | Scenario                          |
|--------|-----------------------------------|
| 400    | Validation errors, malformed JSON |
| 404    | Resource not found                |
| 409    | Data integrity violation          |
| 500    | Unexpected server error           |

## Tests

```bash
mvn test
```
