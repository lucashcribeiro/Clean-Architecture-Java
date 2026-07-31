package com.cleanarchitecture.domain.todos;

import com.cleanarchitecture.sharedkernel.DomainEvent;

import java.util.UUID;

public record TodoItemUpdatedDomainEvent(UUID todoItemId) implements DomainEvent {
}
