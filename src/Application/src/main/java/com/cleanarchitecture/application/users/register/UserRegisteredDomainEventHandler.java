package com.cleanarchitecture.application.users.register;

import com.cleanarchitecture.domain.users.UserRegisteredDomainEvent;
import com.cleanarchitecture.sharedkernel.DomainEventHandler;
import org.springframework.stereotype.Component;

@Component
final class UserRegisteredDomainEventHandler implements DomainEventHandler<UserRegisteredDomainEvent> {

    @Override
    public void handle(UserRegisteredDomainEvent domainEvent) {
        // TODO: Send an email verification link, etc.
    }
}
