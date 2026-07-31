package com.cleanarchitecture.application.todos.update;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.caching.CacheStore;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.todos.TodoCacheKeys;
import com.cleanarchitecture.domain.todos.Priority;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemErrors;
import com.cleanarchitecture.domain.todos.TodoItemUpdatedDomainEvent;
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

class UpdateTodoCommandHandlerTests {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final TodoItemRepository todoItemRepository = mock(TodoItemRepository.class);
    private final UserContext userContext = mock(UserContext.class);
    private final CacheStore cacheStore = mock(CacheStore.class);

    private final UpdateTodoCommandHandler handler = new UpdateTodoCommandHandler(
        todoItemRepository, userContext, cacheStore);

    @Test
    void handle_shouldReturnNotFound_whenTodoDoesNotExist() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        var command = new UpdateTodoCommand(UUID.randomUUID(), "Updated");
        when(todoItemRepository.findByIdAndUserId(command.todoItemId(), USER_ID))
            .thenReturn(Optional.empty());

        // Act
        Result<Void> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(TodoItemErrors.notFound(command.todoItemId()));
    }

    @Test
    void handle_shouldUpdateTodoRaiseEventAndInvalidateCache_whenTodoExists() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        TodoItem todoItem = new TodoItem(USER_ID, "Original", null, List.of(), Priority.LOW, NOW);

        var command = new UpdateTodoCommand(todoItem.getId(), "Updated");
        when(todoItemRepository.findByIdAndUserId(todoItem.getId(), USER_ID))
            .thenReturn(Optional.of(todoItem));

        // Act
        Result<Void> result = handler.handle(command);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(todoItem.getDescription()).isEqualTo("Updated");
        assertThat(todoItem.getDueDate()).isNull();
        assertThat(todoItem.getLabels()).isEmpty();
        assertThat(todoItem.getPriority()).isEqualTo(Priority.LOW);
        assertThat(todoItem.getDomainEvents()).anyMatch(TodoItemUpdatedDomainEvent.class::isInstance);

        verify(todoItemRepository).save(todoItem);
        verify(cacheStore).evict(TodoCacheKeys.byId(USER_ID, todoItem.getId()));
    }
}
