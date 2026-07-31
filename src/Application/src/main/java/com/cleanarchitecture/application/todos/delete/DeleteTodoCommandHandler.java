package com.cleanarchitecture.application.todos.delete;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.caching.CacheStore;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.todos.TodoCacheKeys;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemDeletedDomainEvent;
import com.cleanarchitecture.domain.todos.TodoItemErrors;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Transactional
final class DeleteTodoCommandHandler implements CommandHandler<DeleteTodoCommand, Void> {

    private final TodoItemRepository todoItemRepository;
    private final UserContext userContext;
    private final CacheStore cacheStore;

    DeleteTodoCommandHandler(
            TodoItemRepository todoItemRepository,
            UserContext userContext,
            CacheStore cacheStore) {
        this.todoItemRepository = todoItemRepository;
        this.userContext = userContext;
        this.cacheStore = cacheStore;
    }

    @Override
    public Result<Void> handle(DeleteTodoCommand command) {
        Optional<TodoItem> found = todoItemRepository.findByIdAndUserId(
            command.todoItemId(), userContext.getUserId());

        if (found.isEmpty()) {
            return Result.failure(TodoItemErrors.notFound(command.todoItemId()));
        }

        TodoItem todoItem = found.get();

        todoItem.raise(new TodoItemDeletedDomainEvent(todoItem.getId()));

        todoItemRepository.delete(todoItem);

        cacheStore.evict(TodoCacheKeys.byId(userContext.getUserId(), todoItem.getId()));

        return Result.success();
    }
}
