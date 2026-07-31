package com.cleanarchitecture.application.todos.delete;

import com.cleanarchitecture.application.abstractions.messaging.Command;
import com.cleanarchitecture.application.abstractions.validation.NotEmptyUuid;

import java.util.UUID;

public record DeleteTodoCommand(@NotEmptyUuid UUID todoItemId) implements Command<Void> {
}
