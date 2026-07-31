package com.cleanarchitecture.application.todos.delete;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.caching.CacheStore;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.todos.TodoCacheKeys;
import com.cleanarchitecture.domain.todos.Priority;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemDeletedDomainEvent;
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
import static org.mockito.Mockito.when;

class DeleteTodoCommandHandlerTests {

    private static final UUID USER_ID = UUID.randomUUID();

    private final TodoItemRepository todoItemRepository = mock(TodoItemRepository.class);
    private final UserContext userContext = mock(UserContext.class);
    private final CacheStore cacheStore = mock(CacheStore.class);

    private final DeleteTodoCommandHandler handler = new DeleteTodoCommandHandler(
        todoItemRepository, userContext, cacheStore);

    @Test
    void handle_shouldReturnNotFound_whenTodoDoesNotExist() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        var command = new DeleteTodoCommand(UUID.randomUUID());
        when(todoItemRepository.findByIdAndUserId(command.todoItemId(), USER_ID))
            .thenReturn(Optional.empty());

        // Act
        Result<Void> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(TodoItemErrors.notFound(command.todoItemId()));
    }

    @Test
    void handle_shouldDeleteTodoRaiseEventAndInvalidateCache_whenTodoExists() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        TodoItem todoItem = new TodoItem(
            USER_ID, "Task", null, List.of(), Priority.LOW, Instant.parse("2026-01-01T00:00:00Z"));

        var command = new DeleteTodoCommand(todoItem.getId());
        when(todoItemRepository.findByIdAndUserId(todoItem.getId(), USER_ID))
            .thenReturn(Optional.of(todoItem));

        // Act
        Result<Void> result = handler.handle(command);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(todoItem.getDomainEvents()).anyMatch(TodoItemDeletedDomainEvent.class::isInstance);

        verify(todoItemRepository).delete(todoItem);
        verify(cacheStore).evict(TodoCacheKeys.byId(USER_ID, todoItem.getId()));
    }
}
