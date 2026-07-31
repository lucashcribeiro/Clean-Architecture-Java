package com.cleanarchitecture.application.users.login;

import com.cleanarchitecture.application.abstractions.authentication.PasswordHasher;
import com.cleanarchitecture.application.abstractions.authentication.TokenProvider;
import com.cleanarchitecture.application.abstractions.data.RefreshTokenRepository;
import com.cleanarchitecture.application.abstractions.data.UserRepository;
import com.cleanarchitecture.application.users.AccessTokensResponse;
import com.cleanarchitecture.domain.users.RefreshToken;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginUserCommandHandlerTests {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final UserRepository userRepository = mock(UserRepository.class);
    private final RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
    private final PasswordHasher passwordHasher = mock(PasswordHasher.class);
    private final TokenProvider tokenProvider = mock(TokenProvider.class);
    private final DateTimeProvider dateTimeProvider = mock(DateTimeProvider.class);

    private final LoginUserCommandHandler handler = new LoginUserCommandHandler(
        userRepository, refreshTokenRepository, passwordHasher, tokenProvider, dateTimeProvider);

    @Test
    void handle_shouldReturnWrongCredentials_whenUserDoesNotExist() {
        // Arrange
        var command = new LoginUserCommand("missing@test.com", "password123");
        when(userRepository.findByEmail(command.email())).thenReturn(Optional.empty());

        // Act
        Result<AccessTokensResponse> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(UserErrors.NOT_FOUND_BY_EMAIL);
    }

    @Test
    void handle_shouldReturnWrongCredentials_whenPasswordDoesNotMatch() {
        // Arrange
        User user = new User("ana@test.com", "Ana", "Silva", "hashed");
        var command = new LoginUserCommand(user.getEmail(), "wrong-password");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordHasher.verify("wrong-password", "hashed")).thenReturn(false);

        // Act
        Result<AccessTokensResponse> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(UserErrors.NOT_FOUND_BY_EMAIL);
    }

    @Test
    void handle_shouldReturnTokensAndStoreRefreshToken_whenCredentialsAreValid() {
        // Arrange
        User user = new User("ana@test.com", "Ana", "Silva", "hashed");
        var command = new LoginUserCommand(user.getEmail(), "password123");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordHasher.verify("password123", "hashed")).thenReturn(true);
        when(tokenProvider.create(user)).thenReturn("access-token");
        when(tokenProvider.generateRefreshToken()).thenReturn("refresh-token");
        when(dateTimeProvider.now()).thenReturn(NOW);

        // Act
        Result<AccessTokensResponse> result = handler.handle(command);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue()).isEqualTo(
            new AccessTokensResponse("access-token", "refresh-token"));

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());

        RefreshToken saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo(user.getId());
        assertThat(saved.getExpiresOnUtc()).isAfter(NOW);
    }
}
