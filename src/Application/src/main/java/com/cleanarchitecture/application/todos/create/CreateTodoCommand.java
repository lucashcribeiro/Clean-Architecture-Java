package com.cleanarchitecture.application.todos.create;

import com.cleanarchitecture.application.abstractions.messaging.Command;
import com.cleanarchitecture.application.abstractions.validation.InEnum;
import com.cleanarchitecture.application.abstractions.validation.NotEmptyUuid;
import com.cleanarchitecture.application.abstractions.validation.TodayOrFuture;
import com.cleanarchitecture.domain.todos.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CreateTodoCommand(
    @NotEmptyUuid UUID userId,
    @NotBlank @Size(max = 255) String description,
    @TodayOrFuture Instant dueDate,
    List<String> labels,
    @InEnum(Priority.class) int priority)
    implements Command<UUID> {

    public CreateTodoCommand {
        labels = labels == null ? List.of() : List.copyOf(labels);
    }
}
