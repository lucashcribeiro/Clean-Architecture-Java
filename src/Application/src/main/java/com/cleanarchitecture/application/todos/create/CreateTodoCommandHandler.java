package com.cleanarchitecture.application.todos.create;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.domain.todos.Priority;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemCreatedDomainEvent;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@Transactional
final class CreateTodoCommandHandler implements CommandHandler<CreateTodoCommand, UUID> {

    private final TodoItemRepository todoItemRepository;
    private final UserRepository userRepository;
    private final UserContext userContext;
    private final DateTimeProvider dateTimeProvider;

    CreateTodoCommandHandler(
            TodoItemRepository todoItemRepository,
            UserRepository userRepository,
            UserContext userContext,
            DateTimeProvider dateTimeProvider) {
        this.todoItemRepository = todoItemRepository;
        this.userRepository = userRepository;
        this.userContext = userContext;
        this.dateTimeProvider = dateTimeProvider;
    }

    @Override
    public Result<UUID> handle(CreateTodoCommand command) {
        if (!userContext.getUserId().equals(command.userId())) {
            return Result.failure(UserErrors.unauthorized());
        }

        if (userRepository.findById(command.userId()).isEmpty()) {
            return Result.failure(UserErrors.notFound(command.userId()));
        }

        TodoItem todoItem = new TodoItem(
            command.userId(),
            command.description(),
            command.dueDate(),
            command.labels(),
            Priority.values()[command.priority()],
            dateTimeProvider.now());

        todoItem.raise(new TodoItemCreatedDomainEvent(todoItem.getId()));

        todoItemRepository.save(todoItem);

        return Result.success(todoItem.getId());
    }
}
