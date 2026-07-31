package com.cleanarchitecture.webapi.endpoints.todos;

import com.cleanarchitecture.application.abstractions.messaging.QueryHandler;
import com.cleanarchitecture.application.todos.get.GetTodosQuery;
import com.cleanarchitecture.application.todos.get.TodoResponse;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.webapi.endpoints.Tags;
import com.cleanarchitecture.webapi.infrastructure.ApiResults;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Tag(name = Tags.TODOS)
class GetTodosEndpoint {

    private final QueryHandler<GetTodosQuery, List<TodoResponse>> handler;

    GetTodosEndpoint(QueryHandler<GetTodosQuery, List<TodoResponse>> handler) {
        this.handler = handler;
    }

    @GetMapping("/todos")
    ResponseEntity<?> handle(@RequestParam UUID userId) {
        var query = new GetTodosQuery(userId);

        Result<List<TodoResponse>> result = handler.handle(query);

        return result.match(ResponseEntity::ok, ApiResults::problem);
    }
}
