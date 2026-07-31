package com.cleanarchitecture.application.users.register;

import com.cleanarchitecture.application.abstractions.authentication.PasswordHasher;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.domain.users.UserRegisteredDomainEvent;
import com.cleanarchitecture.sharedkernel.Result;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterUserCommandHandlerTests {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordHasher passwordHasher = mock(PasswordHasher.class);

    private final RegisterUserCommandHandler handler = new RegisterUserCommandHandler(
        userRepository, passwordHasher);

    @Test
    void handle_shouldReturnEmailNotUnique_whenEmailAlreadyExists() {
        // Arrange
        var command = new RegisterUserCommand("taken@test.com", "Ana", "Silva", "password123");
        when(userRepository.existsByEmail(command.email())).thenReturn(true);

        // Act
        Result<UUID> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(UserErrors.EMAIL_NOT_UNIQUE);
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void handle_shouldRegisterUserWithHashedPasswordAndRaiseEvent_whenEmailIsUnique() {
        // Arrange
        var command = new RegisterUserCommand("new@test.com", "Ana", "Silva", "password123");
        when(userRepository.existsByEmail(command.email())).thenReturn(false);
        when(passwordHasher.hash("password123")).thenReturn("hashed");

        // Act
        Result<UUID> result = handler.handle(command);

        // Assert
        assertThat(result.isSuccess()).isTrue();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User saved = captor.getValue();
        assertThat(saved.getEmail()).isEqualTo("new@test.com");
        assertThat(saved.getPasswordHash()).isEqualTo("hashed");
        assertThat(saved.getDomainEvents()).anyMatch(UserRegisteredDomainEvent.class::isInstance);
        assertThat(result.getValue()).isEqualTo(saved.getId());
    }
}
