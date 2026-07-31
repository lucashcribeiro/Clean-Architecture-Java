package com.cleanarchitecture.application.todos.getbyid;

import com.cleanarchitecture.application.abstractions.messaging.Query;

import java.util.UUID;

public record GetTodoByIdQuery(UUID todoItemId) implements Query<TodoResponse> {
}
