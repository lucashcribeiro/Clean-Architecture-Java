package com.cleanarchitecture.domain.todos;

import com.cleanarchitecture.sharedkernel.Error;

import java.util.UUID;

public final class TodoItemErrors {

    private TodoItemErrors() {
    }

    public static Error notFound(UUID todoItemId) {
        return Error.notFound(
            "TodoItems.NotFound",
            "The to-do item with the Id = '%s' was not found".formatted(todoItemId));
    }

    public static Error alreadyCompleted(UUID todoItemId) {
        return Error.problem(
            "TodoItems.AlreadyCompleted",
            "The todo item with Id = '%s' is already completed.".formatted(todoItemId));
    }
}
