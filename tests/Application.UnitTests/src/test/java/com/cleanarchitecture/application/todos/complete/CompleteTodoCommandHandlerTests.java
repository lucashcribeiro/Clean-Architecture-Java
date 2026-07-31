package com.cleanarchitecture.application.todos.complete;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.caching.CacheStore;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.todos.TodoCacheKeys;
import com.cleanarchitecture.domain.todos.Priority;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemCompletedDomainEvent;
import com.cleanarchitecture.domain.todos.TodoItemErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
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

class CompleteTodoCommandHandlerTests {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final TodoItemRepository todoItemRepository = mock(TodoItemRepository.class);
    private final UserContext userContext = mock(UserContext.class);
    private final DateTimeProvider dateTimeProvider = mock(DateTimeProvider.class);
    private final CacheStore cacheStore = mock(CacheStore.class);

    private final CompleteTodoCommandHandler handler = new CompleteTodoCommandHandler(
        todoItemRepository, userContext, dateTimeProvider, cacheStore);

    @Test
    void handle_shouldReturnNotFound_whenTodoDoesNotExist() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        var command = new CompleteTodoCommand(UUID.randomUUID());
        when(todoItemRepository.findByIdAndUserId(command.todoItemId(), USER_ID))
            .thenReturn(Optional.empty());

        // Act
        Result<Void> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(TodoItemErrors.notFound(command.todoItemId()));
    }

    @Test
    void handle_shouldReturnAlreadyCompleted_whenTodoIsCompleted() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        TodoItem todoItem = existingTodo();
        todoItem.setCompleted(true);

        var command = new CompleteTodoCommand(todoItem.getId());
        when(todoItemRepository.findByIdAndUserId(todoItem.getId(), USER_ID))
            .thenReturn(Optional.of(todoItem));

        // Act
        Result<Void> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(TodoItemErrors.alreadyCompleted(todoItem.getId()));
    }

    @Test
    void handle_shouldCompleteTodoRaiseEventAndInvalidateCache_whenTodoExists() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        when(dateTimeProvider.now()).thenReturn(NOW);
        TodoItem todoItem = existingTodo();

        var command = new CompleteTodoCommand(todoItem.getId());
        when(todoItemRepository.findByIdAndUserId(todoItem.getId(), USER_ID))
            .thenReturn(Optional.of(todoItem));

        // Act
        Result<Void> result = handler.handle(command);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(todoItem.isCompleted()).isTrue();
        assertThat(todoItem.getCompletedAt()).isEqualTo(NOW);
        assertThat(todoItem.getDomainEvents()).anyMatch(TodoItemCompletedDomainEvent.class::isInstance);

        verify(todoItemRepository).save(todoItem);
        verify(cacheStore).evict(TodoCacheKeys.byId(USER_ID, todoItem.getId()));
    }

    private static TodoItem existingTodo() {
        return new TodoItem(USER_ID, "Task", null, List.of(), Priority.LOW, NOW);
    }
}
