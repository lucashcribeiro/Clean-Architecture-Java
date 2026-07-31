package com.cleanarchitecture.application.todos.getbyid;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.caching.CacheStore;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.messaging.QueryHandler;
import com.cleanarchitecture.application.todos.TodoCacheKeys;
import com.cleanarchitecture.domain.todos.TodoItemErrors;
import com.cleanarchitecture.sharedkernel.Result;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Transactional(readOnly = true)
final class GetTodoByIdQueryHandler implements QueryHandler<GetTodoByIdQuery, TodoResponse> {

    private final TodoItemRepository todoItemRepository;
    private final UserContext userContext;
    private final CacheStore cacheStore;

    GetTodoByIdQueryHandler(
            TodoItemRepository todoItemRepository,
            UserContext userContext,
            CacheStore cacheStore) {
        this.todoItemRepository = todoItemRepository;
        this.userContext = userContext;
        this.cacheStore = cacheStore;
    }

    @Override
    public Result<TodoResponse> handle(GetTodoByIdQuery query) {
        String cacheKey = TodoCacheKeys.byId(userContext.getUserId(), query.todoItemId());

        Optional<TodoResponse> cached = cacheStore.get(cacheKey, TodoResponse.class);
        if (cached.isPresent()) {
            return Result.success(cached.get());
        }

        return todoItemRepository.findByIdAndUserId(query.todoItemId(), userContext.getUserId())
            .map(todoItem -> new TodoResponse(
                todoItem.getId(),
                todoItem.getUserId(),
                    todoItem.getDescription(),
                    todoItem.getDueDate(),
                    todoItem.getLabels(),
                    todoItem.isCompleted(),
                todoItem.getCreatedAt(),
                todoItem.getCompletedAt()))
            .map(response -> {
                cacheStore.put(cacheKey, response);
                return Result.success(response);
            })
            .orElseGet(() -> Result.failure(TodoItemErrors.notFound(query.todoItemId())));
    }
}
