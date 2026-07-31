package com.cleanarchitecture.webapi.endpoints.todos;

import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.todos.create.CreateTodoCommand;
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
            request.priority());

        Result<UUID> result = handler.handle(command);

        return result.match(ResponseEntity::ok, ApiResults::problem);
    }
}
