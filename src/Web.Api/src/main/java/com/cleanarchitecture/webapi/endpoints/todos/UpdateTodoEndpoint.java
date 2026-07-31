package com.cleanarchitecture.webapi.endpoints.todos;

import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.todos.update.UpdateTodoCommand;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.webapi.endpoints.Tags;
import com.cleanarchitecture.webapi.infrastructure.ApiResults;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Tag(name = Tags.TODOS)
class UpdateTodoEndpoint {

    record Request(String description) {
    }

    private final CommandHandler<UpdateTodoCommand, Void> handler;

    UpdateTodoEndpoint(CommandHandler<UpdateTodoCommand, Void> handler) {
        this.handler = handler;
    }

    @PutMapping("/todos/{todoItemId}")
    ResponseEntity<?> handle(@PathVariable UUID todoItemId, @RequestBody Request request) {
        var command = new UpdateTodoCommand(todoItemId, request.description());

        Result<Void> result = handler.handle(command);

        return result.match(ignored -> ResponseEntity.noContent().build(), ApiResults::problem);
    }
}
