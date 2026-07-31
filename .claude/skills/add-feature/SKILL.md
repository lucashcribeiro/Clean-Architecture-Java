---
name: add-feature
description: Scaffold a complete Clean Architecture feature slice — command or query, custom handler, Jakarta Validation constraints, REST endpoint, and tests (unit, validation, integration). Use when the user asks to add a feature, use case, command, query, or endpoint to this Clean Architecture template.
argument-hint: <feature description, e.g. "archive a todo item" or "get todos due this week">
---

# Add a Feature (Vertical Slice)

Scaffold a full use case following this template's conventions: an application-layer use case with a custom command/query handler, a REST controller in web-api, and tests. No MediatR-style bus — this codebase uses its own `Command`/`Query` interfaces with Spring-discovered handlers and aspect-based decorators.

## Workflow

1. **Classify the use case.** A state change is a **command**; a read is a **query**. Derive names from the existing pattern: use case verb + entity, e.g. `ArchiveTodoCommand`, `GetOverdueTodosQuery`.
2. **Check the domain module.** If the entity, its `{Entity}Errors` class, or a needed domain event doesn't exist, add it first (see the `add-entity` skill). Commands that change state should raise a domain event via `entity.raise(...)`.
3. **Create the application slice** in `src/Application/src/main/java/.../application/{feature}/{usecase}/` — command/query record, handler, response record (queries only). Templates: [references/command-slice.md](references/command-slice.md) and [references/query-slice.md](references/query-slice.md).
4. **Create the endpoint** in `src/Web.Api/src/main/java/.../webapi/endpoints/{feature}/{UseCase}Endpoint.java`. Template: [references/endpoint.md](references/endpoint.md).
5. **Write tests** — handler unit tests, validation tests, and an integration test. Templates: [references/tests.md](references/tests.md).
6. **Verify:** `./mvnw verify` (Docker must be running for integration tests). All modules must pass, including `tests/ArchitectureTests` (ArchUnit layer rules). `verify` also runs Checkstyle and SpotBugs with fail-on-violation — style/bug findings break the build and are reported with file/line in the console.

## Non-negotiable conventions

- **Package = use case.** One package per use case under `application/{feature}/` (e.g. `todos/archive/`), containing all files for that slice, lowercase package names.
- **Handlers are package-private `final` `@Component` classes** with constructor injection, implementing `CommandHandler<TCommand, TResponse>` or `QueryHandler<TQuery, TResponse>`. Void commands use `Command<Void>` + `Result<Void>`. Commands get `@Transactional`; queries get `@Transactional(readOnly = true)`.
- **No manual DI registration.** Handlers are discovered by component scanning; validation and logging decorators (`ValidationAspect`, `LoggingAspect`) wrap them automatically through their interfaces (JDK dynamic proxies — never remove the interface).
- **Return `Result`/`Result<T>`, never throw** for expected failures. Errors come from static factory methods on `{Entity}Errors` in the domain module with codes like `"TodoItems.NotFound"`.
- **Validation lives on the command record** as Jakarta Validation annotations
  (`@NotEmptyUuid` for .NET `Guid.NotEmpty`, `@TodayOrFuture` for due dates,
  `@NotBlank`, `@Size`, ...). It runs automatically via `ValidationAspect` — the
  handler never validates input shape itself. Queries are not validated.
- **Data access via repository ports** in `application.abstractions.data` — never `spring-data`, `jakarta.persistence`, or Infrastructure types inside application (ArchUnit enforces this).
- **Authorization check** in handlers that act on user-owned data: filter by `UserContext.getUserId()` in the repository call (preferred) or compare explicitly and return `UserErrors.unauthorized()`.
- **Queries return a per-slice `{X}Response` record** — never domain entities; do not share DTOs across slices even if identical today. Cache hot reads with `CacheStore` using keys from the `{Feature}CacheKeys` class; invalidate in the commands that mutate the cached data.
- **Endpoints** are one `@RestController` per use case, resolve the handler interface via constructor injection, map request → command, and finish with `result.match(ResponseEntity::ok, ApiResults::problem)` (or `ResponseEntity.noContent().build()` for void commands). Tag with `@Tag(name = Tags.X)`. Routes are protected by default (`SecurityConfig` permits only the auth routes) — add public routes to `SecurityConfig` explicitly and consciously.

## Naming reference

| Artifact | Pattern | Example |
|---|---|---|
| Command | `{Verb}{Entity}Command` | `ArchiveTodoCommand` |
| Query | `Get{X}Query` | `GetOverdueTodosQuery` |
| Handler | `{Command/Query}Handler` | `ArchiveTodoCommandHandler` |
| Response | `{X}Response` | `TodoResponse` |
| Endpoint | `{UseCase}Endpoint.java` in `endpoints/{feature}/` | `endpoints/todos/ArchiveTodoEndpoint.java` |
| Unit test | `{Handler}Tests` | `ArchiveTodoCommandHandlerTests` |
| Test method | `handle_should{Outcome}_when{Condition}` | `handle_shouldReturnNotFound_whenTodoDoesNotExist` |
