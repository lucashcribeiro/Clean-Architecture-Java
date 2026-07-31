package com.cleanarchitecture.sharedkernel;

import java.util.ArrayList;
import java.util.List;

public abstract class Entity {

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    public List<DomainEvent> getDomainEvents() {
        return List.copyOf(domainEvents);
    }

    public void raise(DomainEvent domainEvent) {
        domainEvents.add(domainEvent);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }
}
