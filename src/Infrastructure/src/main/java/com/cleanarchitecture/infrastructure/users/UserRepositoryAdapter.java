package com.cleanarchitecture.infrastructure.users;

import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.infrastructure.domainevents.DomainEventsDispatcher;
import com.cleanarchitecture.sharedkernel.DomainEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final DomainEventsDispatcher domainEventsDispatcher;

    UserRepositoryAdapter(
            UserJpaRepository jpaRepository,
            DomainEventsDispatcher domainEventsDispatcher) {
        this.jpaRepository = jpaRepository;
        this.domainEventsDispatcher = domainEventsDispatcher;
    }

    @Override
    public Optional<User> findById(UUID userId) {
        return jpaRepository.findById(userId);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public void save(User user) {
        List<DomainEvent> domainEvents = extractDomainEvents(user);
        jpaRepository.save(user);
        publishDomainEventsAfterCommit(domainEvents);
    }

    private static List<DomainEvent> extractDomainEvents(User user) {
        List<DomainEvent> domainEvents = user.getDomainEvents();
        user.clearDomainEvents();
        return domainEvents;
    }

    private void publishDomainEventsAfterCommit(List<DomainEvent> domainEvents) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    domainEventsDispatcher.dispatch(domainEvents);
                }
            });
        } else {
            domainEventsDispatcher.dispatch(domainEvents);
        }
    }
}
