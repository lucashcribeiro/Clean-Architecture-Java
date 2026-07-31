package com.cleanarchitecture.application.users.register;

import com.cleanarchitecture.domain.users.UserRegisteredDomainEvent;
import com.cleanarchitecture.sharedkernel.DomainEventHandler;
import org.springframework.stereotype.Component;

/**
 * Second subscriber kept to match the reference and demonstrate fan-out.
 */
@Component
final class UserRegisteredDomainEventHandler1 implements DomainEventHandler<UserRegisteredDomainEvent> {

    @Override
    public void handle(UserRegisteredDomainEvent domainEvent) {
        // TODO: Send an email verification link, etc.
    }
}
