package com.cleanarchitecture.infrastructure.todos;

import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.infrastructure.domainevents.DomainEventsDispatcher;
import com.cleanarchitecture.sharedkernel.DomainEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
class TodoItemRepositoryAdapter implements TodoItemRepository {

    private final TodoItemJpaRepository jpaRepository;
    private final DomainEventsDispatcher domainEventsDispatcher;

    TodoItemRepositoryAdapter(
            TodoItemJpaRepository jpaRepository,
            DomainEventsDispatcher domainEventsDispatcher) {
        this.jpaRepository = jpaRepository;
        this.domainEventsDispatcher = domainEventsDispatcher;
    }

    @Override
    public Optional<TodoItem> findByIdAndUserId(UUID todoItemId, UUID userId) {
        return jpaRepository.findByIdAndUserId(todoItemId, userId);
    }

    @Override
    public List<TodoItem> findAllByUserId(UUID userId) {
        return jpaRepository.findAllByUserId(userId);
    }

    @Override
    public void save(TodoItem todoItem) {
        List<DomainEvent> domainEvents = extractDomainEvents(todoItem);
        jpaRepository.save(todoItem);
        publishDomainEventsAfterCommit(domainEvents);
    }

    @Override
    public void delete(TodoItem todoItem) {
        List<DomainEvent> domainEvents = extractDomainEvents(todoItem);
        jpaRepository.delete(todoItem);
        publishDomainEventsAfterCommit(domainEvents);
    }

    private static List<DomainEvent> extractDomainEvents(TodoItem todoItem) {
        List<DomainEvent> domainEvents = todoItem.getDomainEvents();
        todoItem.clearDomainEvents();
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
