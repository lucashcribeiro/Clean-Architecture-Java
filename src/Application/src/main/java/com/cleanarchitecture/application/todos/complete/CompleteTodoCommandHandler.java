package com.cleanarchitecture.application.todos.complete;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.caching.CacheStore;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.todos.TodoCacheKeys;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemCompletedDomainEvent;
import com.cleanarchitecture.domain.todos.TodoItemErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Transactional
final class CompleteTodoCommandHandler implements CommandHandler<CompleteTodoCommand, Void> {

    private final TodoItemRepository todoItemRepository;
    private final UserContext userContext;
    private final DateTimeProvider dateTimeProvider;
    private final CacheStore cacheStore;

    CompleteTodoCommandHandler(
            TodoItemRepository todoItemRepository,
            UserContext userContext,
            DateTimeProvider dateTimeProvider,
            CacheStore cacheStore) {
        this.todoItemRepository = todoItemRepository;
        this.userContext = userContext;
        this.dateTimeProvider = dateTimeProvider;
        this.cacheStore = cacheStore;
    }

    @Override
    public Result<Void> handle(CompleteTodoCommand command) {
        Optional<TodoItem> found = todoItemRepository.findByIdAndUserId(
            command.todoItemId(), userContext.getUserId());

        if (found.isEmpty()) {
            return Result.failure(TodoItemErrors.notFound(command.todoItemId()));
        }

        TodoItem todoItem = found.get();

        if (todoItem.isCompleted()) {
            return Result.failure(TodoItemErrors.alreadyCompleted(command.todoItemId()));
        }

        todoItem.setCompleted(true);
        todoItem.setCompletedAt(dateTimeProvider.now());

        todoItem.raise(new TodoItemCompletedDomainEvent(todoItem.getId()));

        todoItemRepository.save(todoItem);

        cacheStore.evict(TodoCacheKeys.byId(userContext.getUserId(), todoItem.getId()));

        return Result.success();
    }
}
