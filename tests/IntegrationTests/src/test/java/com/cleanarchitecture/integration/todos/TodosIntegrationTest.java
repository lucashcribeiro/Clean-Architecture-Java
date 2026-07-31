package com.cleanarchitecture.integration.todos;

import com.cleanarchitecture.integration.BaseIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TodosIntegrationTest extends BaseIntegrationTest {

    private record TodoDto(
        UUID id,
        UUID userId,
        String description,
        Instant dueDate,
        List<String> labels,
        boolean isCompleted,
        Instant createdAt,
        Instant completedAt) {
    }

    @Test
    void getTodo_shouldReturn401_whenTokenIsMissing() {
        ResponseEntity<String> response = httpClient.getForEntity(
            "/todos/%s".formatted(UUID.randomUUID()), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void createTodo_shouldPersistTodo_andGetByIdShouldReturnIt() {
        // Arrange
        RegisteredUser user = registerAndLogin();

        // Act
        ResponseEntity<UUID> createResponse = post(
            "/todos",
            createRequest(user.userId(), "Buy milk"),
            user.tokens().accessToken(),
            UUID.class);

        // Assert
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        UUID todoId = createResponse.getBody();

        ResponseEntity<TodoDto> getResponse = get(
            "/todos/%s".formatted(todoId), user.tokens().accessToken(), TodoDto.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().description()).isEqualTo("Buy milk");
        assertThat(getResponse.getBody().userId()).isEqualTo(user.userId());
        assertThat(getResponse.getBody().labels()).containsExactly("errands");
        assertThat(getResponse.getBody().isCompleted()).isFalse();
    }

    @Test
    void getTodoById_shouldReturn404_whenTodoDoesNotExist() {
        RegisteredUser user = registerAndLogin();

        ResponseEntity<String> response = get(
            "/todos/%s".formatted(UUID.randomUUID()), user.tokens().accessToken(), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void createTodo_shouldReturn400_whenDueDateIsBeforeToday() {
        RegisteredUser user = registerAndLogin();
        Instant yesterday = LocalDate.now(ZoneId.systemDefault())
            .minusDays(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant();

        ResponseEntity<String> response = post(
            "/todos",
            Map.of(
                "userId", user.userId(),
                "description", "Past due",
                "dueDate", yesterday.toString(),
                "labels", List.of(),
                "priority", 2),
            user.tokens().accessToken(),
            String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("Validation.General");
    }

    @Test
    void createTodo_shouldReturn400_whenPriorityIsOutOfRange() {
        RegisteredUser user = registerAndLogin();

        ResponseEntity<String> response = post(
            "/todos",
            Map.of(
                "userId", user.userId(),
                "description", "Invalid priority",
                "labels", List.of(),
                "priority", 99),
            user.tokens().accessToken(),
            String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void completeTodo_shouldMarkTodoAsCompleted() {
        // Arrange
        RegisteredUser user = registerAndLogin();
        UUID todoId = post(
            "/todos", createRequest(user.userId(), "Complete me"),
            user.tokens().accessToken(), UUID.class).getBody();

        // Act
        ResponseEntity<Void> completeResponse = put(
            "/todos/%s/complete".formatted(todoId), null,
            user.tokens().accessToken(), Void.class);

        // Assert
        assertThat(completeResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        TodoDto todo = get(
            "/todos/%s".formatted(todoId), user.tokens().accessToken(), TodoDto.class).getBody();
        assertThat(todo.isCompleted()).isTrue();
        assertThat(todo.completedAt()).isNotNull();
    }

    @Test
    void completeTodo_shouldReturn400_whenTodoIsAlreadyCompleted() {
        // Arrange
        RegisteredUser user = registerAndLogin();
        UUID todoId = post(
            "/todos", createRequest(user.userId(), "Twice"),
            user.tokens().accessToken(), UUID.class).getBody();
        put("/todos/%s/complete".formatted(todoId), null,
            user.tokens().accessToken(), Void.class);

        // Act
        ResponseEntity<String> secondComplete = put(
            "/todos/%s/complete".formatted(todoId), null,
            user.tokens().accessToken(), String.class);

        // Assert
        assertThat(secondComplete.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void updateTodo_shouldChangeDescription() {
        // Arrange
        RegisteredUser user = registerAndLogin();
        UUID todoId = post(
            "/todos", createRequest(user.userId(), "Original"),
            user.tokens().accessToken(), UUID.class).getBody();

        // Act
        ResponseEntity<Void> updateResponse = put(
            "/todos/%s".formatted(todoId),
            Map.of("description", "Updated description"),
            user.tokens().accessToken(),
            Void.class);

        // Assert
        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        TodoDto todo = get(
            "/todos/%s".formatted(todoId), user.tokens().accessToken(), TodoDto.class).getBody();
        assertThat(todo.description()).isEqualTo("Updated description");
        assertThat(todo.labels()).containsExactly("errands");
    }

    @Test
    void copyTodo_shouldCreateAnIncompleteCopy() {
        RegisteredUser user = registerAndLogin();
        UUID originalId = post(
            "/todos", createRequest(user.userId(), "Copy me"),
            user.tokens().accessToken(), UUID.class).getBody();

        ResponseEntity<UUID> copyResponse = post(
            "/todos/%s/copy".formatted(originalId),
            Map.of("userId", user.userId(), "todoId", originalId),
            user.tokens().accessToken(),
            UUID.class);

        assertThat(copyResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(copyResponse.getBody()).isNotEqualTo(originalId);

        TodoDto copied = get(
            "/todos/%s".formatted(copyResponse.getBody()),
            user.tokens().accessToken(),
            TodoDto.class).getBody();
        assertThat(copied.description()).isEqualTo("Copy me");
        assertThat(copied.isCompleted()).isFalse();
    }

    @Test
    void deleteTodo_shouldRemoveTodo() {
        // Arrange
        RegisteredUser user = registerAndLogin();
        UUID todoId = post(
            "/todos", createRequest(user.userId(), "Delete me"),
            user.tokens().accessToken(), UUID.class).getBody();

        // Act
        ResponseEntity<Void> deleteResponse = delete(
            "/todos/%s".formatted(todoId), user.tokens().accessToken(), Void.class);

        // Assert
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<String> getResponse = get(
            "/todos/%s".formatted(todoId), user.tokens().accessToken(), String.class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void getTodos_shouldReturnOnlyCurrentUsersTodos() {
        // Arrange
        RegisteredUser user = registerAndLogin();
        post("/todos", createRequest(user.userId(), "Mine"),
            user.tokens().accessToken(), UUID.class);

        // Act
        ResponseEntity<TodoDto[]> response = get(
            "/todos?userId=%s".formatted(user.userId()),
            user.tokens().accessToken(),
            TodoDto[].class);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody()[0].description()).isEqualTo("Mine");
    }

    private static Map<String, Object> createRequest(UUID userId, String description) {
        return Map.of(
            "userId", userId,
            "description", description,
            "labels", List.of("errands"),
            "priority", 2);
    }
}
