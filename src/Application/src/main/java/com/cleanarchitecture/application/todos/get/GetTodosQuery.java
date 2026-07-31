package com.cleanarchitecture.application.todos.get;

import com.cleanarchitecture.application.abstractions.messaging.Query;

import java.util.List;
import java.util.UUID;

public record GetTodosQuery(UUID userId) implements Query<List<TodoResponse>> {
}
