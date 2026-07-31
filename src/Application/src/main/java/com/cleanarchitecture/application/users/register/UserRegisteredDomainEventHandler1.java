package com.cleanarchitecture.application.users.register;

import com.cleanarchitecture.domain.users.UserRegisteredDomainEvent;
import com.cleanarchitecture.sharedkernel.DomainEventHandler;
import org.springframework.stereotype.Component;

@Component
final class UserRegisteredDomainEventHandler1 implements DomainEventHandler<UserRegisteredDomainEvent> {

    @Override
    public void handle(UserRegisteredDomainEvent domainEvent) {
    }
}
