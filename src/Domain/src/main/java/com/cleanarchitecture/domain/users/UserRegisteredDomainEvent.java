package com.cleanarchitecture.domain.users;

import com.cleanarchitecture.sharedkernel.DomainEvent;

import java.util.UUID;

public record UserRegisteredDomainEvent(UUID userId) implements DomainEvent {
}
