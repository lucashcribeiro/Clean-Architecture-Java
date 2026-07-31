package com.cleanarchitecture.application.todos.get;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.messaging.QueryHandler;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional(readOnly = true)
final class GetTodosQueryHandler implements QueryHandler<GetTodosQuery, List<TodoResponse>> {

    private final TodoItemRepository todoItemRepository;
    private final UserContext userContext;

    GetTodosQueryHandler(TodoItemRepository todoItemRepository, UserContext userContext) {
        this.todoItemRepository = todoItemRepository;
        this.userContext = userContext;
    }

    @Override
    public Result<List<TodoResponse>> handle(GetTodosQuery query) {
        if (!userContext.getUserId().equals(query.userId())) {
            return Result.failure(UserErrors.unauthorized());
        }

        List<TodoResponse> todos = todoItemRepository.findAllByUserId(query.userId())
            .stream()
            .map(todoItem -> new TodoResponse(
                todoItem.getId(),
                todoItem.getUserId(),
                todoItem.getDescription(),
                todoItem.getDueDate(),
                todoItem.getLabels(),
                todoItem.isCompleted(),
                todoItem.getCreatedAt(),
                todoItem.getCompletedAt()))
            .toList();

        return Result.success(todos);
    }
}
