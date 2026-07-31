package com.cleanarchitecture.infrastructure.domainevents;

import com.cleanarchitecture.sharedkernel.DomainEvent;
import com.cleanarchitecture.sharedkernel.DomainEventHandler;
import org.springframework.core.GenericTypeResolver;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
class SpringDomainEventsDispatcher implements DomainEventsDispatcher {

    private final List<DomainEventHandler<? extends DomainEvent>> handlers;

    SpringDomainEventsDispatcher(List<DomainEventHandler<? extends DomainEvent>> handlers) {
        this.handlers = List.copyOf(handlers);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void dispatch(Collection<DomainEvent> domainEvents) {
        for (DomainEvent domainEvent : domainEvents) {
            for (DomainEventHandler<? extends DomainEvent> handler : handlers) {
                Class<?> eventType = GenericTypeResolver.resolveTypeArgument(
                    handler.getClass(), DomainEventHandler.class);

                if (eventType != null && eventType.isInstance(domainEvent)) {
                    ((DomainEventHandler<DomainEvent>) handler).handle(domainEvent);
                }
            }
        }
    }
}
