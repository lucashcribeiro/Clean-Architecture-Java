package com.cleanarchitecture.application.todos.getbyid;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.caching.CacheStore;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.todos.TodoCacheKeys;
import com.cleanarchitecture.domain.todos.Priority;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemErrors;
import com.cleanarchitecture.sharedkernel.Result;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GetTodoByIdQueryHandlerTests {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final TodoItemRepository todoItemRepository = mock(TodoItemRepository.class);
    private final UserContext userContext = mock(UserContext.class);
    private final CacheStore cacheStore = mock(CacheStore.class);

    private final GetTodoByIdQueryHandler handler = new GetTodoByIdQueryHandler(
        todoItemRepository, userContext, cacheStore);

    @Test
    void handle_shouldReturnNotFound_whenTodoDoesNotExist() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        var query = new GetTodoByIdQuery(UUID.randomUUID());
        when(cacheStore.get(TodoCacheKeys.byId(USER_ID, query.todoItemId()), TodoResponse.class))
            .thenReturn(Optional.empty());
        when(todoItemRepository.findByIdAndUserId(query.todoItemId(), USER_ID))
            .thenReturn(Optional.empty());

        // Act
        Result<TodoResponse> result = handler.handle(query);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(TodoItemErrors.notFound(query.todoItemId()));
    }

    @Test
    void handle_shouldReturnTodoAndCacheIt_whenTodoExists() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        TodoItem todoItem = new TodoItem(USER_ID, "Task", null, List.of("home"), Priority.LOW, NOW);

        var query = new GetTodoByIdQuery(todoItem.getId());
        String cacheKey = TodoCacheKeys.byId(USER_ID, todoItem.getId());
        when(cacheStore.get(cacheKey, TodoResponse.class)).thenReturn(Optional.empty());
        when(todoItemRepository.findByIdAndUserId(todoItem.getId(), USER_ID))
            .thenReturn(Optional.of(todoItem));

        // Act
        Result<TodoResponse> result = handler.handle(query);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().id()).isEqualTo(todoItem.getId());
        assertThat(result.getValue().description()).isEqualTo("Task");
        verify(cacheStore).put(cacheKey, result.getValue());
    }

    @Test
    void handle_shouldReturnCachedTodo_whenCacheHit() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        UUID todoItemId = UUID.randomUUID();
        var cached = new TodoResponse(
            todoItemId, USER_ID, "Cached", null, List.of(), false, NOW, null);

        var query = new GetTodoByIdQuery(todoItemId);
        when(cacheStore.get(TodoCacheKeys.byId(USER_ID, todoItemId), TodoResponse.class))
            .thenReturn(Optional.of(cached));

        // Act
        Result<TodoResponse> result = handler.handle(query);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue()).isEqualTo(cached);
        verifyNoInteractions(todoItemRepository);
    }
}
