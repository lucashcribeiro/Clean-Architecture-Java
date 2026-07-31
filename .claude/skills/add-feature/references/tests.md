# Test Templates

Stack: JUnit 5 + AssertJ + Mockito (unit), Jakarta `Validator` (validation), `@SpringBootTest` + Testcontainers PostgreSQL over real HTTP (integration). Every new use case gets all three.

## Handler unit tests

`tests/Application.UnitTests/src/test/java/.../application/{feature}/{usecase}/{UseCase}CommandHandlerTests.java` — same package as the handler (handlers are package-private). Mock only the ports (`TodoItemRepository`, `UserContext`, `DateTimeProvider`, `CacheStore`); construct the handler directly.

Cover: each failure path (one test per guard clause) and the happy path including persisted state and raised domain events.

```java
package com.cleanarchitecture.application.todos.archive;

// imports...

class ArchiveTodoCommandHandlerTests {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final TodoItemRepository todoItemRepository = mock(TodoItemRepository.class);
    private final UserContext userContext = mock(UserContext.class);
    private final DateTimeProvider dateTimeProvider = mock(DateTimeProvider.class);

    private final ArchiveTodoCommandHandler handler = new ArchiveTodoCommandHandler(
        todoItemRepository, userContext, dateTimeProvider);

    @Test
    void handle_shouldReturnNotFound_whenTodoDoesNotExist() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        var command = new ArchiveTodoCommand(UUID.randomUUID());
        when(todoItemRepository.findByIdAndUserId(command.todoItemId(), USER_ID))
            .thenReturn(Optional.empty());

        // Act
        Result<Void> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(TodoItemErrors.notFound(command.todoItemId()));
    }

    @Test
    void handle_shouldArchiveTodoAndRaiseDomainEvent_whenTodoExists() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        when(dateTimeProvider.now()).thenReturn(NOW);
        TodoItem todoItem = new TodoItem(USER_ID, "Archive me", null, List.of(), Priority.LOW, NOW);
        when(todoItemRepository.findByIdAndUserId(todoItem.getId(), USER_ID))
            .thenReturn(Optional.of(todoItem));

        // Act
        Result<Void> result = handler.handle(new ArchiveTodoCommand(todoItem.getId()));

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(todoItem.isArchived()).isTrue();
        assertThat(todoItem.getDomainEvents()).anyMatch(TodoItemArchivedDomainEvent.class::isInstance);
        verify(todoItemRepository).save(todoItem);
    }
}
```

Conventions:
- Test names: `handle_should{Outcome}_when{Condition}`.
- `// Arrange` / `// Act` / `// Assert` comments in every test.
- Assert failures by comparing the exact error: `assertThat(result.getError()).isEqualTo(TodoItemErrors.notFound(id))`.
- Fixed instants (`Instant.parse(...)`) — never `Instant.now()` in tests.
- If the command invalidates a cache, `verify(cacheStore).evict({Feature}CacheKeys.x(...))`.

## Validation tests

`tests/Application.UnitTests/src/test/java/.../application/{feature}/{Feature}ValidatorsTests.java` (extend the existing file if present). One class covers all commands of a feature, using the plain Jakarta `Validator`:

```java
private static final Validator validator =
    Validation.buildDefaultValidatorFactory().getValidator();

@Test
void archiveTodoCommand_shouldHaveViolation_whenTodoItemIdIsNull() {
    var command = new ArchiveTodoCommand(null);

    Set<ConstraintViolation<ArchiveTodoCommand>> violations = validator.validate(command);

    assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("todoItemId"));
}
```

Cover each constraint's failure plus one fully-valid command (`assertThat(violations).isEmpty()`).

## Integration tests

`tests/IntegrationTests/src/test/java/.../integration/{feature}/{Feature}IntegrationTest.java` (extend the existing file if present; the `*IntegrationTest` suffix is what maven-failsafe picks up). Inherit `BaseIntegrationTest` — it runs the real API against a Testcontainers PostgreSQL and provides `httpClient`, `registerAndLogin()`, and authenticated `get/post/put/patch/delete` helpers. Tests go through real HTTP, never call handlers directly. Define private response DTO records inside the test class.

```java
@Test
void archiveTodo_shouldMarkTodoAsArchived() {
    // Arrange
    RegisteredUser user = registerAndLogin();
    UUID todoId = post("/todos", createRequest(user.userId(), "Archive me"),
        user.tokens().accessToken(), UUID.class).getBody();

    // Act
    ResponseEntity<Void> response = patch(
        "/todos/%s/archive".formatted(todoId), user.tokens().accessToken(), Void.class);

    // Assert
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
}
```

Minimum coverage per endpoint: one unauthorized test (no token → 401) if it's a new route family, one happy-path test asserting observable state via a follow-up GET, and one failure translation test (e.g. unknown id → 404) when the handler has failure paths.

## Run

```bash
./mvnw verify          # everything (Docker required for integration tests)
./mvnw test            # unit + architecture tests only
```

Architecture tests (ArchUnit) fail the build if a layer dependency rule is violated — fix the dependency, never the test.
