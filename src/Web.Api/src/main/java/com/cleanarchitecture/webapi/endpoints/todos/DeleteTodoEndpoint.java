package com.cleanarchitecture.webapi.endpoints.todos;

import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.todos.delete.DeleteTodoCommand;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.webapi.endpoints.Tags;
import com.cleanarchitecture.webapi.infrastructure.ApiResults;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Tag(name = Tags.TODOS)
class DeleteTodoEndpoint {

    private final CommandHandler<DeleteTodoCommand, Void> handler;

    DeleteTodoEndpoint(CommandHandler<DeleteTodoCommand, Void> handler) {
        this.handler = handler;
    }

    @DeleteMapping("/todos/{todoItemId}")
    ResponseEntity<?> handle(@PathVariable UUID todoItemId) {
        var command = new DeleteTodoCommand(todoItemId);

        Result<Void> result = handler.handle(command);

        return result.match(ignored -> ResponseEntity.noContent().build(), ApiResults::problem);
    }
}
