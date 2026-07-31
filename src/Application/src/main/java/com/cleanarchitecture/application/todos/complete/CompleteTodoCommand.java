package com.cleanarchitecture.application.todos.complete;

import com.cleanarchitecture.application.abstractions.messaging.Command;
import com.cleanarchitecture.application.abstractions.validation.NotEmptyUuid;

import java.util.UUID;

public record CompleteTodoCommand(@NotEmptyUuid UUID todoItemId) implements Command<Void> {
}
