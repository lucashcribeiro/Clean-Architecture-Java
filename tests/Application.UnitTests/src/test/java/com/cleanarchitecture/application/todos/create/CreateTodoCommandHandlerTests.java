package com.cleanarchitecture.application.todos.create;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.domain.todos.Priority;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemCreatedDomainEvent;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CreateTodoCommandHandlerTests {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final TodoItemRepository todoItemRepository = mock(TodoItemRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserContext userContext = mock(UserContext.class);
    private final DateTimeProvider dateTimeProvider = mock(DateTimeProvider.class);

    private final CreateTodoCommandHandler handler = new CreateTodoCommandHandler(
        todoItemRepository, userRepository, userContext, dateTimeProvider);

    @Test
    void handle_shouldReturnUnauthorized_whenCommandUserIsNotTheCurrentUser() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);

        var command = new CreateTodoCommand(
            UUID.randomUUID(), "Buy milk", null, List.of(), 1);

        // Act
        Result<UUID> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(UserErrors.unauthorized());
        verifyNoInteractions(todoItemRepository);
    }

    @Test
    void handle_shouldReturnNotFound_whenUserDoesNotExist() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        when(userRepository.findById(USER_ID)).thenReturn(java.util.Optional.empty());

        var command = new CreateTodoCommand(
            USER_ID, "Buy milk", null, List.of(), 1);

        // Act
        Result<UUID> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(UserErrors.notFound(USER_ID));
        verifyNoInteractions(todoItemRepository);
    }

    @Test
    void handle_shouldCreateTodoAndRaiseDomainEvent_whenCommandIsValid() {
        // Arrange
        when(userContext.getUserId()).thenReturn(USER_ID);
        when(dateTimeProvider.now()).thenReturn(NOW);
        when(userRepository.findById(USER_ID))
            .thenReturn(java.util.Optional.of(new User(
                "user@test.com", "Test", "User", "hash")));

        var command = new CreateTodoCommand(
            USER_ID, "Buy milk", null, List.of("home"), 2);

        // Act
        Result<UUID> result = handler.handle(command);

        // Assert
        assertThat(result.isSuccess()).isTrue();

        ArgumentCaptor<TodoItem> captor = ArgumentCaptor.forClass(TodoItem.class);
        verify(todoItemRepository).save(captor.capture());

        TodoItem saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo(USER_ID);
        assertThat(saved.getDescription()).isEqualTo("Buy milk");
        assertThat(saved.getLabels()).containsExactly("home");
        assertThat(saved.getPriority()).isEqualTo(Priority.MEDIUM);
        assertThat(saved.getCreatedAt()).isEqualTo(NOW);
        assertThat(saved.getDomainEvents()).anyMatch(TodoItemCreatedDomainEvent.class::isInstance);
        assertThat(result.getValue()).isEqualTo(saved.getId());
    }
}
