---
name: add-tests
description: Backfill missing tests for existing use cases in the Clean Architecture template — handler unit tests, Jakarta Validation tests, and HTTP integration tests. Use when the user asks to add, improve, or backfill test coverage.
argument-hint: <use case or feature to cover, e.g. "CompleteTodoCommand" or "the Users feature">
---

# Add Tests for an Existing Use Case

Backfill the three test types this template expects for every slice. Read the target handler/command/endpoint first, then mirror the structure of the closest existing test class.

## Workflow

1. **Locate the slice.** Find the command/query, handler, and endpoint for the target use case. List every distinct outcome: each guard clause (`return Result.failure(...)`) and the happy path.
2. **Check what already exists** in `tests/Application.UnitTests/src/test/java/.../application/{feature}/` and `tests/IntegrationTests/src/test/java/.../integration/{feature}/` — extend existing classes, don't duplicate.
3. **Write handler unit tests** — one test per failure path plus one happy path asserting mutated state and raised domain events (and cache eviction where applicable).
4. **Write validation tests** (commands only) — one failing test per constraint plus one fully-valid command.
5. **Write integration tests** — happy path over real HTTP with state asserted via a follow-up GET; error translation (404/409/400/500) where the handler has failure paths; 401 without a token if the route family is new.
6. **Run** `./mvnw verify` (Docker must be running for the integration tests) and fix failures before finishing. Checkstyle also lints test sources and SpotBugs runs at `verify` — a style finding in a test breaks the build just like a failing assertion.

## Conventions

- **Frameworks:** JUnit 5 + AssertJ + Mockito; plain Jakarta `Validator` for validation tests (`Validation.buildDefaultValidatorFactory().getValidator()`).
- **Unit test location:** same package as the handler (handlers are package-private) in `tests/Application.UnitTests/src/test/java`. Mock only the ports (`TodoItemRepository`, `UserContext`, `DateTimeProvider`, `PasswordHasher`, `TokenProvider`, `CacheStore`) — construct the handler directly, never spin up Spring.
- **Integration test base:** extend `BaseIntegrationTest` (Testcontainers PostgreSQL + real HTTP via `TestRestTemplate`); use `registerAndLogin()` and the authenticated `get/post/put/patch/delete` helpers. Class name must end in `IntegrationTest` (failsafe convention). Define private response DTO records inside the test class.
- **Naming:** classes `{Handler}Tests` / `{Feature}ValidatorsTests` / `{Feature}IntegrationTest`; methods `handle_should{Outcome}_when{Condition}` (unit) or `{action}_should{Outcome}[_when{Condition}]` (integration).
- **Structure:** `// Arrange` / `// Act` / `// Assert` comments in every test.
- **Assertions:** compare exact domain errors (`assertThat(result.getError()).isEqualTo(TodoItemErrors.notFound(id))`); assert observable state via a follow-up GET (integration); assert domain events with `assertThat(entity.getDomainEvents()).anyMatch(XDomainEvent.class::isInstance)`; fixed `Instant.parse(...)` timestamps.

Full annotated templates: [../add-feature/references/tests.md](../add-feature/references/tests.md) (if the `add-feature` skill is installed) or mirror `CreateTodoCommandHandlerTests`, `TodoValidatorsTests`, and `TodosIntegrationTest` in this repo.
