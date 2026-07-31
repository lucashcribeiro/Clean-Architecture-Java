# Query Slice Templates

Files go in `src/Application/src/main/java/.../application/{feature}/{usecase}/`. Queries are reads: no validation constraints, no domain events, no mutation.

## Query

```java
package com.cleanarchitecture.application.todos.getoverdue;

import com.cleanarchitecture.application.abstractions.messaging.Query;

import java.util.List;

public record GetOverdueTodosQuery() implements Query<List<TodoResponse>> {
}
```

With parameters: `public record GetTodoByIdQuery(UUID todoItemId) implements Query<TodoResponse> {}`

## Response record

Lives next to the query. Flat, serialization-friendly, never a domain entity.

```java
package com.cleanarchitecture.application.todos.getoverdue;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TodoResponse(
    UUID id,
    UUID userId,
    String description,
    Instant dueDate,
    List<String> labels,
    boolean isCompleted,
    Instant createdAt,
    Instant completedAt) {
}
```

Each use-case package owns its own `TodoResponse` — do not share DTOs across slices even if they look identical today.

## Handler

Scope to the current user, map entities to the response record:

```java
package com.cleanarchitecture.application.todos.getoverdue;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.messaging.QueryHandler;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional(readOnly = true)
final class GetOverdueTodosQueryHandler implements QueryHandler<GetOverdueTodosQuery, List<TodoResponse>> {

    private final TodoItemRepository todoItemRepository;
    private final UserContext userContext;
    private final DateTimeProvider dateTimeProvider;

    GetOverdueTodosQueryHandler(
            TodoItemRepository todoItemRepository,
            UserContext userContext,
            DateTimeProvider dateTimeProvider) {
        this.todoItemRepository = todoItemRepository;
        this.userContext = userContext;
        this.dateTimeProvider = dateTimeProvider;
    }

    @Override
    public Result<List<TodoResponse>> handle(GetOverdueTodosQuery query) {
        List<TodoResponse> todos = todoItemRepository.findAllByUserId(userContext.getUserId())
            .stream()
            .filter(todoItem -> !todoItem.isCompleted()
                && todoItem.getDueDate() != null
                && todoItem.getDueDate().isBefore(dateTimeProvider.now()))
            .map(todoItem -> new TodoResponse(
                todoItem.getId(),
                todoItem.getUserId(),
                todoItem.getDescription(),
                todoItem.getDueDate(),
                todoItem.getLabels(),
                todoItem.isCompleted(),
                todoItem.getCreatedAt(),
                todoItem.getCompletedAt()))
            .toList();

        return Result.success(todos);
    }
}
```

For single-item queries, return `Result.failure(TodoItemErrors.notFound(id))` when nothing matches. If a filter becomes hot, push it down into the repository port as a dedicated method (implemented with a derived query or JPQL in the infrastructure adapter).

## Caching (optional, hot reads only)

Check the `CacheStore` first, load and populate on miss — key comes from the feature's cache-keys class (see `GetTodoByIdQueryHandler` for the live example):

```java
package com.cleanarchitecture.application.todos;

public final class TodoCacheKeys {

    private TodoCacheKeys() {
    }

    public static String byId(UUID userId, UUID todoItemId) {
        return "todos-%s-%s".formatted(userId, todoItemId);
    }
}
```

```java
Optional<TodoResponse> cached = cacheStore.get(cacheKey, TodoResponse.class);
if (cached.isPresent()) {
    return Result.success(cached.get());
}
// ...load from the repository, map to the response...
cacheStore.put(cacheKey, response);
```

Every command that mutates the cached data must invalidate the same key with `cacheStore.evict(...)`. If you can't enumerate the affected keys, don't cache.
