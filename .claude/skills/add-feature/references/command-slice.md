# Command Slice Templates

Files go in `src/Application/src/main/java/com/cleanarchitecture/application/{feature}/{usecase}/`. Replace `{feature}` (plural, e.g. `todos`), `{Entity}` (e.g. `TodoItem`), and use-case names throughout.

## Command

A record with Jakarta Validation constraints. `Command<Void>` for void commands, `Command<T>` when the handler returns a value:

```java
package com.cleanarchitecture.application.todos.archive;

import com.cleanarchitecture.application.abstractions.messaging.Command;
import com.cleanarchitecture.application.abstractions.validation.NotEmptyUuid;

import java.util.UUID;

public record ArchiveTodoCommand(@NotEmptyUuid UUID todoItemId) implements Command<Void> {
}
```

- `Command<Void>` → handler returns `Result<Void>` (endpoint responds `204 No Content`).
- `Command<UUID>` → handler returns `Result<UUID>` (endpoint responds `200 OK`).
- Constraints (`@NotEmptyUuid`, `@TodayOrFuture`, `@NotBlank`, `@Size`,
  `@Email`, ...) run automatically via `ValidationAspect` before the handler.

## Handler

Package-private `final` `@Component` with `@Transactional`, constructor injection, repository ports for data access. Guard clauses return `Result.failure` with domain errors; the happy path mutates, raises a domain event, saves, and returns.

```java
package com.cleanarchitecture.application.todos.archive;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemArchivedDomainEvent;
import com.cleanarchitecture.domain.todos.TodoItemErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Transactional
final class ArchiveTodoCommandHandler implements CommandHandler<ArchiveTodoCommand, Void> {

    private final TodoItemRepository todoItemRepository;
    private final UserContext userContext;
    private final DateTimeProvider dateTimeProvider;

    ArchiveTodoCommandHandler(
            TodoItemRepository todoItemRepository,
            UserContext userContext,
            DateTimeProvider dateTimeProvider) {
        this.todoItemRepository = todoItemRepository;
        this.userContext = userContext;
        this.dateTimeProvider = dateTimeProvider;
    }

    @Override
    public Result<Void> handle(ArchiveTodoCommand command) {
        Optional<TodoItem> found = todoItemRepository.findByIdAndUserId(
            command.todoItemId(), userContext.getUserId());

        if (found.isEmpty()) {
            return Result.failure(TodoItemErrors.notFound(command.todoItemId()));
        }

        TodoItem todoItem = found.get();

        if (todoItem.isArchived()) {
            return Result.failure(TodoItemErrors.alreadyArchived(command.todoItemId()));
        }

        todoItem.setArchived(true);
        todoItem.setArchivedAt(dateTimeProvider.now());

        todoItem.raise(new TodoItemArchivedDomainEvent(todoItem.getId()));

        todoItemRepository.save(todoItem);

        return Result.success();
    }
}
```

Notes:
- Ownership: filter by `userContext.getUserId()` in the repository call (preferred) or compare explicitly and return `Result.failure(UserErrors.unauthorized())`.
- `DateTimeProvider` (from shared-kernel) for timestamps — never `Instant.now()` directly in application code.
- If the command invalidates cached query data, inject `CacheStore` and call `cacheStore.evict({Feature}CacheKeys.x(...))` after saving.
- Domain events are dispatched by the repository adapter on `save`/`delete` — raise before saving.

## Domain additions (if needed)

Error factory on the existing `{Entity}Errors` class in `src/Domain/src/main/java/.../domain/{feature}/`:

```java
public static Error alreadyArchived(UUID todoItemId) {
    return Error.problem(
        "TodoItems.AlreadyArchived",
        "The todo item with the Id = '%s' is already archived".formatted(todoItemId));
}
```

Error type → HTTP status (via `ApiResults.problem`): `notFound` → 404,
`conflict` → 409, `problem`/validation → 400, `failure` → 500.
`UserErrors.unauthorized()` intentionally is a failure to match the .NET reference;
missing/invalid authentication is handled by Spring Security as 401.

Domain event, one file each in `src/Domain/src/main/java/.../domain/{feature}/`:

```java
package com.cleanarchitecture.domain.todos;

import com.cleanarchitecture.sharedkernel.DomainEvent;

import java.util.UUID;

public record TodoItemArchivedDomainEvent(UUID todoItemId) implements DomainEvent {
}
```

Optional event handler (application layer, in the use-case package):

```java
package com.cleanarchitecture.application.todos.archive;

import com.cleanarchitecture.domain.todos.TodoItemArchivedDomainEvent;
import com.cleanarchitecture.sharedkernel.DomainEventHandler;
import org.springframework.stereotype.Component;

@Component
final class TodoItemArchivedDomainEventHandler implements DomainEventHandler<TodoItemArchivedDomainEvent> {

    @Override
    public void handle(TodoItemArchivedDomainEvent domainEvent) {
        // Side effects here (notifications, projections, ...)
    }
}
```
