# Endpoint Templates

One `@RestController` per use case in `src/Web.Api/src/main/java/.../webapi/endpoints/{feature}/{UseCase}Endpoint.java`. Controllers are auto-discovered by component scanning — no registration needed.

## Command with response body (POST → 200 + value)

```java
package com.cleanarchitecture.webapi.endpoints.todos;

import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.todos.create.CreateTodoCommand;
import com.cleanarchitecture.domain.todos.Priority;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.webapi.endpoints.Tags;
import com.cleanarchitecture.webapi.infrastructure.ApiResults;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@Tag(name = Tags.TODOS)
class CreateTodoEndpoint {

    record Request(
        UUID userId,
        String description,
        Instant dueDate,
        List<String> labels,
        int priority) {
    }

    private final CommandHandler<CreateTodoCommand, UUID> handler;

    CreateTodoEndpoint(CommandHandler<CreateTodoCommand, UUID> handler) {
        this.handler = handler;
    }

    @PostMapping("/todos")
    ResponseEntity<?> handle(@RequestBody Request request) {
        var command = new CreateTodoCommand(
            request.userId(),
            request.description(),
            request.dueDate(),
            request.labels() == null ? List.of() : request.labels(),
            toPriority(request.priority()));

        Result<UUID> result = handler.handle(command);

        return result.match(ResponseEntity::ok, ApiResults::problem);
    }

    private static Priority toPriority(int value) {
        return value >= 0 && value < Priority.values().length
            ? Priority.values()[value]
            : null;
    }
}
```

## Void command from path variable (PUT/PATCH/DELETE → 204)

```java
@RestController
@Tag(name = Tags.TODOS)
class ArchiveTodoEndpoint {

    private final CommandHandler<ArchiveTodoCommand, Void> handler;

    ArchiveTodoEndpoint(CommandHandler<ArchiveTodoCommand, Void> handler) {
        this.handler = handler;
    }

    @PatchMapping("/todos/{todoItemId}/archive")
    ResponseEntity<?> handle(@PathVariable UUID todoItemId) {
        var command = new ArchiveTodoCommand(todoItemId);

        Result<Void> result = handler.handle(command);

        return result.match(ignored -> ResponseEntity.noContent().build(), ApiResults::problem);
    }
}
```

## Query (GET → 200)

```java
@RestController
@Tag(name = Tags.TODOS)
class GetOverdueTodosEndpoint {

    private final QueryHandler<GetOverdueTodosQuery, List<TodoResponse>> handler;

    GetOverdueTodosEndpoint(QueryHandler<GetOverdueTodosQuery, List<TodoResponse>> handler) {
        this.handler = handler;
    }

    @GetMapping("/todos/overdue")
    ResponseEntity<?> handle() {
        var query = new GetOverdueTodosQuery();

        Result<List<TodoResponse>> result = handler.handle(query);

        return result.match(ResponseEntity::ok, ApiResults::problem);
    }
}
```

## Rules

- Routes are lowercase, plural, no trailing slash: `/todos`, `/todos/{todoItemId}`, `/users/{userId}`. Typed path variables (`UUID`) — malformed ids are rejected before the handler runs.
- The nested `Request` record exists only when there's a JSON body; it maps 1:1 to the command inside the method.
- Inject the handler interface (`CommandHandler<...>` / `QueryHandler<...>`) — the decorated instance (logging + validation) is what Spring provides.
- Always add `@Tag(name = Tags.{Feature})` — add the feature constant to `Tags.java` if new.
- Security is deny-by-default: `SecurityConfig` requires authentication for every route except the explicitly permitted auth routes. Only touch `SecurityConfig` to make a route public, and say so in the PR.
- Failures never get hand-rolled responses — `ApiResults.problem` translates the `Error` to RFC 7807 ProblemDetails with the right status code.
