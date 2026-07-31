package com.cleanarchitecture.webapi.endpoints.todos;

import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.todos.copy.CopyTodoCommand;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.webapi.endpoints.Tags;
import com.cleanarchitecture.webapi.infrastructure.ApiResults;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Tag(name = Tags.TODOS)
class CopyTodoEndpoint {

    record Request(UUID userId, UUID todoId) {
    }

    private final CommandHandler<CopyTodoCommand, UUID> handler;

    CopyTodoEndpoint(CommandHandler<CopyTodoCommand, UUID> handler) {
        this.handler = handler;
    }

    @PostMapping("/todos/{todoId}/copy")
    ResponseEntity<?> handle(@PathVariable UUID todoId, @RequestBody Request request) {
        var command = new CopyTodoCommand(request.userId(), todoId);

        Result<UUID> result = handler.handle(command);

        return result.match(ResponseEntity::ok, ApiResults::problem);
    }
}
