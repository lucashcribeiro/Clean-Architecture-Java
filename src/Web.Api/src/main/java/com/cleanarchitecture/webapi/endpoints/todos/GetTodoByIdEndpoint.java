package com.cleanarchitecture.webapi.endpoints.todos;

import com.cleanarchitecture.application.abstractions.messaging.QueryHandler;
import com.cleanarchitecture.application.todos.getbyid.GetTodoByIdQuery;
import com.cleanarchitecture.application.todos.getbyid.TodoResponse;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.webapi.endpoints.Tags;
import com.cleanarchitecture.webapi.infrastructure.ApiResults;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Tag(name = Tags.TODOS)
class GetTodoByIdEndpoint {

    private final QueryHandler<GetTodoByIdQuery, TodoResponse> handler;

    GetTodoByIdEndpoint(QueryHandler<GetTodoByIdQuery, TodoResponse> handler) {
        this.handler = handler;
    }

    @GetMapping("/todos/{todoItemId}")
    ResponseEntity<?> handle(@PathVariable UUID todoItemId) {
        var query = new GetTodoByIdQuery(todoItemId);

        Result<TodoResponse> result = handler.handle(query);

        return result.match(ResponseEntity::ok, ApiResults::problem);
    }
}
