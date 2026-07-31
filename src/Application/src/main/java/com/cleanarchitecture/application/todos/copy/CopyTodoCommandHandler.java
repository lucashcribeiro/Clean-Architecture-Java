package com.cleanarchitecture.application.todos.copy;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemCreatedDomainEvent;
import com.cleanarchitecture.domain.todos.TodoItemErrors;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@Transactional
final class CopyTodoCommandHandler implements CommandHandler<CopyTodoCommand, UUID> {

    private final TodoItemRepository todoItemRepository;
    private final UserRepository userRepository;
    private final DateTimeProvider dateTimeProvider;
    private final UserContext userContext;

    CopyTodoCommandHandler(
            TodoItemRepository todoItemRepository,
            UserRepository userRepository,
            DateTimeProvider dateTimeProvider,
            UserContext userContext) {
        this.todoItemRepository = todoItemRepository;
        this.userRepository = userRepository;
        this.dateTimeProvider = dateTimeProvider;
        this.userContext = userContext;
    }

    @Override
    public Result<UUID> handle(CopyTodoCommand command) {
        if (!userContext.getUserId().equals(command.userId())) {
            return Result.failure(UserErrors.unauthorized());
        }

        if (userRepository.findById(command.userId()).isEmpty()) {
            return Result.failure(UserErrors.notFound(command.userId()));
        }

        return todoItemRepository.findByIdAndUserId(command.todoId(), command.userId())
            .map(existing -> copy(existing, command.userId()))
            .orElseGet(() -> Result.failure(TodoItemErrors.notFound(command.todoId())));
    }

    private Result<UUID> copy(TodoItem existing, UUID userId) {
        TodoItem copied = new TodoItem(
            userId,
            existing.getDescription(),
            existing.getDueDate(),
            existing.getLabels(),
            existing.getPriority(),
            dateTimeProvider.now());

        copied.raise(new TodoItemCreatedDomainEvent(copied.getId()));
        todoItemRepository.save(copied);

        return Result.success(copied.getId());
    }
}
