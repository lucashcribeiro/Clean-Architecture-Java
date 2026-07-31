package com.cleanarchitecture.application.todos.copy;

import com.cleanarchitecture.application.abstractions.authentication.UserContext;
import com.cleanarchitecture.application.abstractions.data.TodoItemRepository;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.domain.todos.Priority;
import com.cleanarchitecture.domain.todos.TodoItem;
import com.cleanarchitecture.domain.todos.TodoItemCreatedDomainEvent;
import com.cleanarchitecture.domain.todos.TodoItemErrors;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CopyTodoCommandHandlerTests {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final TodoItemRepository todoRepository = mock(TodoItemRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final DateTimeProvider dateTimeProvider = mock(DateTimeProvider.class);
    private final UserContext userContext = mock(UserContext.class);
    private final CopyTodoCommandHandler handler = new CopyTodoCommandHandler(
        todoRepository, userRepository, dateTimeProvider, userContext);

    @Test
    void handle_shouldReturnUnauthorized_whenUserDoesNotOwnRequest() {
        when(userContext.getUserId()).thenReturn(USER_ID);
        CopyTodoCommand command = new CopyTodoCommand(UUID.randomUUID(), UUID.randomUUID());

        var result = handler.handle(command);

        assertThat(result.getError()).isEqualTo(UserErrors.unauthorized());
        verifyNoInteractions(todoRepository, userRepository);
    }

    @Test
    void handle_shouldReturnNotFound_whenTodoDoesNotExist() {
        when(userContext.getUserId()).thenReturn(USER_ID);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user()));
        CopyTodoCommand command = new CopyTodoCommand(USER_ID, UUID.randomUUID());
        when(todoRepository.findByIdAndUserId(command.todoId(), USER_ID))
            .thenReturn(Optional.empty());

        var result = handler.handle(command);

        assertThat(result.getError()).isEqualTo(TodoItemErrors.notFound(command.todoId()));
    }

    @Test
    void handle_shouldCopyTodoAndRaiseCreatedEvent() {
        when(userContext.getUserId()).thenReturn(USER_ID);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user()));
        when(dateTimeProvider.now()).thenReturn(NOW);
        TodoItem original = new TodoItem(
            USER_ID, "Original", NOW.plusSeconds(3600), List.of("work"), Priority.TOP, NOW);
        when(todoRepository.findByIdAndUserId(original.getId(), USER_ID))
            .thenReturn(Optional.of(original));

        var result = handler.handle(new CopyTodoCommand(USER_ID, original.getId()));

        assertThat(result.isSuccess()).isTrue();
        ArgumentCaptor<TodoItem> captor = ArgumentCaptor.forClass(TodoItem.class);
        verify(todoRepository).save(captor.capture());
        TodoItem copy = captor.getValue();
        assertThat(copy.getId()).isEqualTo(result.getValue());
        assertThat(copy.getDescription()).isEqualTo(original.getDescription());
        assertThat(copy.getLabels()).containsExactly("work");
        assertThat(copy.isCompleted()).isFalse();
        assertThat(copy.getDomainEvents()).anyMatch(TodoItemCreatedDomainEvent.class::isInstance);
    }

    private static User user() {
        return new User("user@test.com", "Test", "User", "hash");
    }
}
