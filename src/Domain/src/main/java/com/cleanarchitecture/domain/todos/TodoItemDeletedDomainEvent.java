package com.cleanarchitecture.domain.todos;

import com.cleanarchitecture.sharedkernel.DomainEvent;

import java.util.UUID;

public record TodoItemDeletedDomainEvent(UUID todoItemId) implements DomainEvent {
}
