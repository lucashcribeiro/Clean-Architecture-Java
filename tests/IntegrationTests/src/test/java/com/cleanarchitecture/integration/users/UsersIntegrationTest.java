package com.cleanarchitecture.integration.users;

import com.cleanarchitecture.integration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UsersIntegrationTest extends BaseIntegrationTest {

    private record UserDto(UUID id, String email, String firstName, String lastName) {
    }

    @Test
    void register_shouldReturnUserId() {
        ResponseEntity<UUID> response = httpClient.postForEntity(
            "/users/register",
            new RegisterRequest("register-%s@test.com".formatted(UUID.randomUUID()),
                "Ana", "Silva", "password123"),
            UUID.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void register_shouldReturn409_whenEmailIsAlreadyTaken() {
        // Arrange
        String email = "duplicate-%s@test.com".formatted(UUID.randomUUID());
        httpClient.postForEntity(
            "/users/register",
            new RegisterRequest(email, "Ana", "Silva", "password123"),
            UUID.class);

        // Act
        ResponseEntity<String> response = httpClient.postForEntity(
            "/users/register",
            new RegisterRequest(email, "Ana", "Silva", "password123"),
            String.class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void register_shouldReturn400_whenPasswordIsTooShort() {
        ResponseEntity<String> response = httpClient.postForEntity(
            "/users/register",
            new RegisterRequest("weak-%s@test.com".formatted(UUID.randomUUID()),
                "Ana", "Silva", "short"),
            String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void login_shouldReturnAccessAndRefreshTokens() {
        // Arrange
        String email = "login-%s@test.com".formatted(UUID.randomUUID());
        httpClient.postForEntity(
            "/users/register",
            new RegisterRequest(email, "Ana", "Silva", "password123"),
            UUID.class);

        // Act
        ResponseEntity<Tokens> response = httpClient.postForEntity(
            "/users/login",
            new LoginRequest(email, "password123"),
            Tokens.class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().accessToken()).isNotBlank();
        assertThat(response.getBody().refreshToken()).isNotBlank();
    }

    @Test
    void login_shouldReturn404_whenPasswordIsWrong() {
        // Arrange
        String email = "wrongpass-%s@test.com".formatted(UUID.randomUUID());
        httpClient.postForEntity(
            "/users/register",
            new RegisterRequest(email, "Ana", "Silva", "password123"),
            UUID.class);

        // Act
        ResponseEntity<String> response = httpClient.postForEntity(
            "/users/login",
            new LoginRequest(email, "not-the-password"),
            String.class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void getUserById_shouldReturnUser_whenRequestingOwnData() {
        // Arrange
        RegisteredUser user = registerAndLogin();

        // Act
        ResponseEntity<UserDto> response = get(
            "/users/%s".formatted(user.userId()), user.tokens().accessToken(), UserDto.class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().id()).isEqualTo(user.userId());
        assertThat(response.getBody().firstName()).isEqualTo("Integration");
    }

    @Test
    void getUserById_shouldReturn500_whenRequestingAnotherUsersData() {
        // Arrange
        RegisteredUser user = registerAndLogin();
        RegisteredUser otherUser = registerAndLogin();

        // Act
        ResponseEntity<String> response = get(
            "/users/%s".formatted(otherUser.userId()), user.tokens().accessToken(), String.class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void refresh_shouldRotateRefreshToken() {
        // Arrange
        RegisteredUser user = registerAndLogin();
        String originalRefreshToken = user.tokens().refreshToken();

        // Act
        ResponseEntity<Tokens> refreshResponse = httpClient.postForEntity(
            "/users/refresh-token",
            Map.of("refreshToken", originalRefreshToken),
            Tokens.class);

        // Assert
        assertThat(refreshResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(refreshResponse.getBody().refreshToken()).isNotEqualTo(originalRefreshToken);

        // The used refresh token was rotated and must no longer work.
        ResponseEntity<String> reuseResponse = httpClient.postForEntity(
            "/users/refresh-token",
            Map.of("refreshToken", originalRefreshToken),
            String.class);
        assertThat(reuseResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void refresh_shouldReturn400_whenTokenIsInvalid() {
        ResponseEntity<String> response = httpClient.postForEntity(
            "/users/refresh-token",
            Map.of("refreshToken", "this-token-does-not-exist"),
            String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
