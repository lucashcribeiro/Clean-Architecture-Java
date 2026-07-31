---
name: ca-review
description: Review pending changes against the Clean Architecture template's conventions — layer boundaries, Result-based error handling, slice structure, validation, endpoints, and test coverage. Use when the user asks to review changes, check conventions, or audit a feature before committing.
argument-hint: [optional: specific files or feature to review; defaults to the working-tree diff]
---

# Clean Architecture Convention Review

Review the given scope (default: `git diff` + untracked files) against this template's conventions. Report findings with file:line references, ordered by severity. Do not fix anything unless asked.

## Checklist

### Layer boundaries (violations are blockers)

- Domain references only shared-kernel — no Spring, no `jakarta.persistence`, no `jakarta.validation`, no Application/Infrastructure/Web types.
- Application references domain + shared-kernel; data access exclusively through the repository ports in `application.abstractions.data`; no `org.springframework.data`, `org.springframework.web`, or `jakarta.persistence` imports; no Infrastructure types.
- Persistence details (tables, columns, relationships) live exclusively in `src/Infrastructure/src/main/resources/META-INF/orm.xml` + Flyway migrations, never on entities.
- Web-api endpoints contain no business logic — only request→command mapping and result matching.
- ArchUnit (`tests/ArchitectureTests`) covers most of this — but review for *semantic* leaks it can't catch (e.g. an application handler encoding SQL assumptions, an endpoint doing entity mutation).

### Slice structure

- One package per use case under `application/{feature}/{usecase}/`; the endpoint mirrors it at `webapi/endpoints/{feature}/{UseCase}Endpoint.java`.
- Naming: `{Verb}{Entity}Command` / `Get{X}Query` / `...Handler` / `{X}Response`.
- Handlers are package-private `final` `@Component` classes implementing `CommandHandler<>`/`QueryHandler<>` with `@Transactional` (`readOnly = true` for queries) — no handler without its interface, no manual bean registration.
- Response records are per-slice; handlers never return domain entities.

### Error handling

- Expected failures return `Result`/`Result<Void>` — no exceptions for control flow, no try/catch around business rules.
- Errors come from static `{Entity}Errors` factories with `"{Feature}.{Reason}"` codes and the semantically correct type (`notFound`/`conflict`/`problem`/`failure`). `UserErrors.unauthorized()` is intentionally a `failure` (500), not 401/403.
- Endpoints translate failures only via `result.match(..., ApiResults::problem)` — no hand-rolled error responses.

### Validation & security

- Every command record declares Jakarta constraints for input shape; handlers don't re-check input shape (but do enforce business rules).
- Handlers acting on user-owned data enforce ownership: filter by `UserContext.getUserId()` in the repository call or return `UserErrors.unauthorized()`.
- New routes are protected by default; any change to `SecurityConfig`'s permitted routes is intentional and called out.
- No `Instant.now()` / `LocalDateTime.now()` in application code — use `DateTimeProvider`.

### State changes & caching

- Commands that mutate state raise a domain event via `entity.raise(new XDomainEvent(id))` **before** `repository.save(...)` (the adapter dispatches on save).
- Any `CacheStore`-cached read has matching invalidation (`cacheStore.evict`) in every command that mutates that data; keys come from the `{Feature}CacheKeys` class.
- New entities have an orm.xml block **and** a matching Flyway migration (`ddl-auto: validate` will fail at runtime if they disagree).

### Tests

- New/changed handlers have unit tests covering every `Result.failure` path plus the happy path (mutated state + domain events).
- New/changed commands have validation tests per constraint.
- New/changed endpoints have integration tests over real HTTP (class suffix `IntegrationTest`).
- Test naming and Arrange/Act/Assert structure match existing tests.

## Output format

Group findings as **Blockers** (layer violations, missing auth/ownership, thrown exceptions for expected failures, missing migration), **Convention violations** (naming, structure, error codes, missing events/invalidation), and **Test gaps**. For each: `file:line`, what's wrong, and the one-line fix. Close with a verdict: ready to commit, or what must change first. If everything passes, say so and run `./mvnw verify` to confirm (`verify` includes Checkstyle and SpotBugs — mention any style/bug findings in the verdict).
