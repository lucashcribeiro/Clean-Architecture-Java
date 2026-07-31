package com.cleanarchitecture.application.users.refresh;

import com.cleanarchitecture.application.abstractions.authentication.TokenProvider;
import com.cleanarchitecture.application.abstractions.data.RefreshTokenRepository;
import com.cleanarchitecture.application.users.AccessTokensResponse;
import com.cleanarchitecture.domain.users.RefreshToken;
import com.cleanarchitecture.domain.users.User;
import com.cleanarchitecture.domain.users.UserErrors;
import com.cleanarchitecture.sharedkernel.DateTimeProvider;
import com.cleanarchitecture.sharedkernel.Result;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RefreshTokenCommandHandlerTests {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
    private final TokenProvider tokenProvider = mock(TokenProvider.class);
    private final DateTimeProvider dateTimeProvider = mock(DateTimeProvider.class);

    private final RefreshTokenCommandHandler handler = new RefreshTokenCommandHandler(
        refreshTokenRepository, tokenProvider, dateTimeProvider);

    @Test
    void handle_shouldReturnInvalid_whenRefreshTokenDoesNotExist() {
        // Arrange
        var command = new RefreshTokenCommand("unknown");
        when(refreshTokenRepository.findByToken("unknown")).thenReturn(Optional.empty());

        // Act
        Result<AccessTokensResponse> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(UserErrors.INVALID_REFRESH_TOKEN);
    }

    @Test
    void handle_shouldReturnInvalid_whenRefreshTokenIsExpired() {
        // Arrange
        User user = new User("ana@test.com", "Ana", "Silva", "hashed");
        RefreshToken expired = new RefreshToken("expired", user.getId(), NOW.minusSeconds(60));

        var command = new RefreshTokenCommand("expired");
        when(refreshTokenRepository.findByToken("expired")).thenReturn(Optional.of(expired));
        when(dateTimeProvider.now()).thenReturn(NOW);

        // Act
        Result<AccessTokensResponse> result = handler.handle(command);

        // Assert
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getError()).isEqualTo(UserErrors.INVALID_REFRESH_TOKEN);
    }

    @Test
    void handle_shouldRotateRefreshTokenAndReturnNewTokens_whenRefreshTokenIsValid() {
        // Arrange
        User user = new User("ana@test.com", "Ana", "Silva", "hashed");
        RefreshToken refreshToken = new RefreshToken("old-value", user.getId(), NOW.plusSeconds(3600));
        refreshToken.setUser(user);

        var command = new RefreshTokenCommand("old-value");
        when(refreshTokenRepository.findByToken("old-value")).thenReturn(Optional.of(refreshToken));
        when(dateTimeProvider.now()).thenReturn(NOW);
        when(tokenProvider.generateRefreshToken()).thenReturn("new-value");
        when(tokenProvider.create(user)).thenReturn("new-access-token");

        // Act
        Result<AccessTokensResponse> result = handler.handle(command);

        // Assert
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue()).isEqualTo(
            new AccessTokensResponse("new-access-token", "new-value"));
        assertThat(refreshToken.getToken()).isEqualTo("new-value");
        assertThat(refreshToken.getExpiresOnUtc()).isAfter(NOW);
        verify(refreshTokenRepository).save(refreshToken);
    }
}
