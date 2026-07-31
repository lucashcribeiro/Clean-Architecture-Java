package com.cleanarchitecture.application.todos.update;

import com.cleanarchitecture.application.abstractions.messaging.Command;
import com.cleanarchitecture.application.abstractions.validation.NotEmptyUuid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateTodoCommand(
    @NotEmptyUuid UUID todoItemId,
    @NotBlank @Size(max = 500) String description)
    implements Command<Void> {
}
