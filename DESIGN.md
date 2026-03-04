# Match Service (Matches + MatchOdds) - Design / Implementation Notes

This document summarizes the key design decisions and implementation details of the `match-service` Spring Boot application (Matches and MatchOdds CRUD API). It complements the Swagger/OpenAPI documentation (`/swagger-ui.html`) and the high-level notes in `README.md`.

## 1. Scope and Goals

- Provide a REST API for managing sports `Match` records and their `MatchOdds`.
- Follow production-style conventions: layered architecture, CQRS-style DTO naming, validation, consistent error responses (RFC 9457 `ProblemDetail`), Swagger docs, and structured logging.

## 2. Tech Stack

- Java: 25
- Spring Boot: 3.5.11
- Build tool: Maven
- Persistence: PostgreSQL (runtime)
- ORM: Spring Data JPA (Hibernate)
- DB migrations: Flyway
- Validation: Jakarta Bean Validation (`spring-boot-starter-validation`)
- Object mapping: MapStruct (compile-time mapping)
- Boilerplate reduction: Lombok
- API documentation: springdoc-openapi (Swagger UI)
- Logging: SLF4J + Logback with MDC correlation (traceId)
- Testing: JUnit 5 + Spring Boot Test + MockMvc + Mockito (H2 used for tests)

Key dependency versions are defined in `pom.xml`.

## 3. High-Level Architecture

Layered, package-by-feature structure:

- `controller`: HTTP layer, thin controllers, request validation, HTTP semantics (status codes, Location header).
- `service`: interfaces that define the use-cases.
- `service.impl`: implementations, transactional boundaries, logging, orchestration.
- `repository`: Spring Data repositories (JPA).
- `entity`: JPA entities and enums.
- `projection`: Spring Data interface projections for optimized reads.
- `mapper`: MapStruct mappers for request/response conversions.
- `exception`: custom exceptions and global RFC 9457 error handling.
- `config`: Swagger/OpenAPI configuration.

Request flow (simplified):

`Controller` -> `Service (interface)` -> `ServiceImpl (@Transactional)` -> `Repository` -> DB

Mapping is done at the boundaries:

- `Request` -> `Entity` (MapStruct)
- `Entity`/`Projection` -> `Response` (MapStruct, or direct mapping where appropriate)

## 4. Domain Model and Relationships

### 4.1 Entities

**Match**

- `id`: Long, PK, generated
- `description`: String, required, max 200
- `matchDate`: LocalDate, required
- `matchTime`: LocalTime, required
- `teamA`: String, required, max 50
- `teamB`: String, required, max 50
- `sport`: enum `Sport` (stored as STRING)

**MatchOdds**

- `id`: Long, PK, generated
- `match`: Many-to-One, required (FK `match_id`)
- `specifier`: String, required, max 10 (e.g. `1`, `X`, `2`)
- `odd`: BigDecimal, required, `NUMERIC(10,2)`

### 4.2 Relationship

- One `Match` has many `MatchOdds`.
- Deleting a match deletes its odds:
  - JPA: `cascade = ALL` + `orphanRemoval = true`
  - DB: FK uses `ON DELETE CASCADE`

### 4.3 DB Constraints

- Uniqueness constraint prevents duplicate odds per match:
  - Unique (`match_id`, `specifier`)

Schema is created and data is seeded via Flyway migrations:

- `src/main/resources/db/migration/V1__create_schema.sql`
- `src/main/resources/db/migration/V2__insert_dummy_data.sql`

## 5. API Design

### 5.1 Base Path

- `/api/v1`

### 5.2 Endpoints

**Matches**

- `POST /api/v1/matches` -> `201 Created`, returns body, sets `Location: /api/v1/matches/{id}`
- `GET /api/v1/matches` -> `200 OK`
- `GET /api/v1/matches/{id}` -> `200 OK` or `404 Not Found`
- `PUT /api/v1/matches/{id}` -> `204 No Content` or `404 Not Found`
- `DELETE /api/v1/matches/{id}` -> `204 No Content` or `404 Not Found`

**Match Odds (nested under Match)**

- `POST /api/v1/matches/{matchId}/odds` -> `201 Created`, returns body, sets `Location: .../odds/{id}`
- `GET /api/v1/matches/{matchId}/odds` -> `200 OK` (or `404 Not Found` if match does not exist)
- `GET /api/v1/matches/{matchId}/odds/{id}` -> `200 OK` or `404 Not Found`
- `PUT /api/v1/matches/{matchId}/odds/{id}` -> `204 No Content` or `404 Not Found`
- `DELETE /api/v1/matches/{matchId}/odds/{id}` -> `204 No Content` or `404 Not Found`

### 5.3 Payload Types

CQRS-style naming (no `DTO` suffix):

- `MatchCreateRequest`, `MatchUpdateRequest`
- `MatchOddsCreateRequest`, `MatchOddsUpdateRequest`
- `MatchResponse`, `MatchOddsResponse`

### 5.4 Swagger / OpenAPI

- Swagger UI: `/swagger-ui.html`
- OpenAPI JSON: `/api-docs`

Controllers annotate endpoints with `@Operation` and `@ApiResponse` and include example payloads.

## 6. Validation

Request validation is enforced via:

- `@Valid` on controller request bodies
- Jakarta Bean Validation annotations on request records, for example:
  - `@NotBlank`, `@Size(...)`
  - `@NotNull`
  - `@DecimalMin("0.01")`

Validation failures return a consistent `ProblemDetail` response with a `fieldErrors` map.

## 7. Persistence and Data Access

### 7.1 Repositories

- `MatchRepository` extends `JpaRepository<Match, Long>`
- `MatchOddsRepository` extends `JpaRepository<MatchOdds, Long>`

### 7.2 Projections (read optimization)

The read path uses interface projections to avoid fetching full entities when only a subset is needed:

- `MatchSummaryView` for match list and match-by-id reads
- `MatchOddsView` for odds list-by-match reads

This keeps responses small and avoids accidental entity graph serialization.

## 8. Mapping (MapStruct)

MapStruct is used for compile-time, type-safe mappings.

- `MatchMapper`
  - `MatchCreateRequest` -> `Match`
  - `Match`/`MatchSummaryView` -> `MatchResponse`
  - Update in-place via `@MappingTarget`
  - `id` and `matchOdds` are ignored when mapping from requests
- `MatchOddsMapper`
  - `MatchOddsCreateRequest` -> `MatchOdds` (ignores `id` and `match`)
  - `MatchOdds` -> `MatchOddsResponse` (maps `match.id` -> `matchId`)
  - Update in-place via `@MappingTarget`

Annotation processing is configured in `pom.xml` via `maven-compiler-plugin` (MapStruct + Lombok binding).

## 9. Error Handling (RFC 9457 Problem Details)

Centralized exception handling lives in:

- `src/main/java/com/angelosisoufi/match_service/exception/GlobalExceptionHandler.java`

It returns `org.springframework.http.ProblemDetail` and covers:

- Validation errors (`MethodArgumentNotValidException`) -> 400 + `fieldErrors`
- Constraint violations (`ConstraintViolationException`) -> 400 + `violations`
- Not found (`EntityNotFoundException`) -> 404
- Data integrity (`DataIntegrityViolationException`) -> 409
- Malformed JSON (`HttpMessageNotReadableException`) -> 400
- Fallback (`RuntimeException`) -> 500 (generic message, logs stacktrace)

Common `ProblemDetail` properties include:

- `title`, `status`, `detail`
- `type`: currently uses `about:blank`
- `timestamp`: `OffsetDateTime.now()`
- `traceId`: included when available (see Logging section)

## 10. Logging and Traceability

### 10.1 logback-spring.xml

Configuration is in `src/main/resources/logback-spring.xml`:

- Console + rolling file appender
- Log file default location: `./logs`
- Daily rotation, `maxHistory=30`, `totalSizeCap=20GB`
- Pattern includes `%X{traceId:-}` to correlate logs with requests
- Logger levels:
  - `com.angelosisoufi` at `DEBUG`
  - `org.springframework` at `INFO`
  - `org.hibernate` at `INFO`

### 10.2 traceId correlation (MDC)

`TraceIdFilter` (`OncePerRequestFilter`) generates a `traceId` per request:

- stores it in SLF4J MDC (`MDC.put("traceId", ...)`)
- returns it to clients via header `X-Trace-Id`
- removes it in a `finally` block to avoid leaking across requests

The global exception handler attaches `traceId` to `ProblemDetail` responses when present, so clients can report an error with a traceId and the server logs can be searched quickly.

## 11. Configuration and Runtime

`src/main/resources/application.properties` contains:

- PostgreSQL datasource settings
- `spring.jpa.hibernate.ddl-auto=validate` (schema managed by Flyway; Hibernate validates)
- Springdoc paths for OpenAPI and Swagger UI

PostgreSQL can be started locally via:

- `docker-compose.yml` (Postgres 16)

## 12. Testing Strategy

Tests are split into:

- Service unit tests using Mockito:
  - `MatchServiceImplTest`
  - `MatchOddsServiceImplTest`
- Web layer tests using MockMvc:
  - `MatchControllerTest` (validates status codes, headers, and ProblemDetail responses)

`spring-boot-starter-test` provides JUnit 5, Mockito, AssertJ, and MockMvc support.

## 13. Best Practices Applied

- Thin controllers, business logic in services.
- Constructor injection only (via Lombok `@RequiredArgsConstructor`).
- Explicit transactional boundaries at service layer:
  - class-level `@Transactional(readOnly = true)`
  - method-level `@Transactional` for writes
- DTO naming aligned with CQRS style (Create/Update requests, Response records).
- MapStruct for mapping (compile-time, explicit) instead of reflection-based mappers.
- Interface projections for read queries to reduce DB and serialization overhead.
- RFC 9457 `ProblemDetail` for consistent errors.
- Logging strategy with MDC-based trace correlation and rolling logs.

## 14. Notes / Possible Extensions

- Add per-error stable `type` URIs (instead of `about:blank`) that point to internal documentation pages.
- Disable `spring.jpa.show-sql=true` for production deployments.
- **Sport-aware specifier validation**: Currently `specifier` is a free-text field (e.g. `1`, `X`, `2`). A future improvement could enforce sport-specific rules — for example, football allows `1` (home win), `X` (draw), and `2` (away win), while basketball only allows `1` and `2` (no draw). This could be implemented as a custom `@Validator` annotation or a service-layer check, keeping the validation logic decoupled from the persistence layer. This was intentionally left out to keep the current scope focused on core CRUD and schema design.
