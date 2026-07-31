package com.cleanarchitecture.application.todos.copy;

import com.cleanarchitecture.application.abstractions.messaging.Command;
import com.cleanarchitecture.application.abstractions.validation.NotEmptyUuid;

import java.util.UUID;

public record CopyTodoCommand(
    @NotEmptyUuid UUID userId,
    @NotEmptyUuid UUID todoId)
    implements Command<UUID> {
}
