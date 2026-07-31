package com.cleanarchitecture.sharedkernel;

public interface DomainEventHandler<T extends DomainEvent> {

    void handle(T domainEvent);
}
