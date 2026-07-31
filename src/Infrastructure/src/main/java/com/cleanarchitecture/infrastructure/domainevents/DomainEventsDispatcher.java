package com.cleanarchitecture.infrastructure.domainevents;

import com.cleanarchitecture.sharedkernel.DomainEvent;

import java.util.Collection;

public interface DomainEventsDispatcher {

    void dispatch(Collection<DomainEvent> domainEvents);
}
