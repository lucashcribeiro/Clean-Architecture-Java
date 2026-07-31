package com.cleanarchitecture.application.todos.getbyid;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TodoResponse(
    UUID id,
    UUID userId,
    String description,
    Instant dueDate,
    List<String> labels,
    boolean isCompleted,
    Instant createdAt,
    Instant completedAt) {

    public TodoResponse {
        labels = labels == null ? null : List.copyOf(labels);
    }
}
