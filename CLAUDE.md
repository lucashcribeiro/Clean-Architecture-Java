# Clean Architecture Template (Java)

Java 25 LTS + Spring Boot 4.1.0 multi-module project. Maven is pinned by the
wrapper at 3.9.16. `../clean-architecture .net` is the read-only contract and
architecture reference; never edit it from this repository.

## Build and test

```bash
./mvnw test
./mvnw verify
./mvnw -B -pl src/Web.Api -am package -DskipTests
java -jar src/Web.Api/target/web-api-1.0.0-exec.jar
```

`verify` requires Docker for Testcontainers. It also runs compiler warnings as
errors, Checkstyle, SpotBugs, ArchUnit and JaCoCo.

## Module layout

- `src/SharedKernel` — Result, Error, Entity and DomainEvent; Java only.
- `src/Domain` — entities, error catalogs and events; framework-free.
- `src/Application` — vertical slices, command/query handlers and ports.
- `src/Infrastructure` — orm.xml, Flyway, JWT, BCrypt, Caffeine and adapters.
- `src/Web.Api` — one REST controller per use case, ProblemDetail, rate limiting,
  OpenAPI and observability.
- `tests/Application.UnitTests` — handler and validation tests.
- `tests/ArchitectureTests` — ArchUnit layer rules.
- `tests/IntegrationTests` — real HTTP with Testcontainers PostgreSQL.

Dependencies point inward. Application never uses Infrastructure or Web types;
Domain never uses Spring, JPA or Jakarta Validation.

## Conventions

One package per use case. Handlers return `Result`/`Result<T>` and never throw for
expected failures. Errors come from `{Entity}Errors`; commands raise domain events;
ownership uses `UserContext`; cached reads have matching invalidation. Every slice
has unit, validation and HTTP integration coverage.

The exact API and feature correspondence with .NET is recorded in `PARITY.md`.
Reusable implementation instructions live in `.claude/skills/`.
