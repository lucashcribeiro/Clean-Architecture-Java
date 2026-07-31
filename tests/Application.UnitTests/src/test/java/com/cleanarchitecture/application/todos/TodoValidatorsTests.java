package com.cleanarchitecture.application.todos;

import com.cleanarchitecture.application.todos.complete.CompleteTodoCommand;
import com.cleanarchitecture.application.todos.copy.CopyTodoCommand;
import com.cleanarchitecture.application.todos.create.CreateTodoCommand;
import com.cleanarchitecture.application.todos.delete.DeleteTodoCommand;
import com.cleanarchitecture.application.todos.update.UpdateTodoCommand;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * One class covers the constraints of every command in the feature.
 * The same Jakarta Validator runs automatically via ValidationAspect at runtime.
 */
class TodoValidatorsTests {

    private static final Validator validator =
        Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void createTodoCommand_shouldHaveViolation_whenUserIdIsNull() {
        var command = new CreateTodoCommand(null, "Task", null, List.of(), 1);

        Set<ConstraintViolation<CreateTodoCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("userId"));
    }

    @Test
    void createTodoCommand_shouldHaveViolation_whenUserIdIsEmpty() {
        var command = new CreateTodoCommand(
            new UUID(0, 0), "Task", null, List.of(), 1);

        Set<ConstraintViolation<CreateTodoCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("userId"));
    }

    @Test
    void createTodoCommand_shouldHaveViolation_whenDescriptionIsBlank() {
        var command = new CreateTodoCommand(UUID.randomUUID(), "", null, List.of(), 1);

        Set<ConstraintViolation<CreateTodoCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description"));
    }

    @Test
    void createTodoCommand_shouldHaveViolation_whenDescriptionIsTooLong() {
        var command = new CreateTodoCommand(
            UUID.randomUUID(), "x".repeat(256), null, List.of(), 1);

        Set<ConstraintViolation<CreateTodoCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description"));
    }

    @Test
    void createTodoCommand_shouldHaveNoViolations_whenCommandIsValid() {
        var command = new CreateTodoCommand(
            UUID.randomUUID(), "Task", null, List.of("home"), 1);

        Set<ConstraintViolation<CreateTodoCommand>> violations = validator.validate(command);

        assertThat(violations).isEmpty();
    }

    @Test
    void createTodoCommand_shouldHaveViolation_whenDueDateIsBeforeToday() {
        Instant yesterday = LocalDate.now(ZoneId.systemDefault())
            .minusDays(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant();
        var command = new CreateTodoCommand(
            UUID.randomUUID(), "Task", yesterday, List.of(), 1);

        Set<ConstraintViolation<CreateTodoCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("dueDate"));
    }

    @Test
    void updateTodoCommand_shouldHaveViolation_whenDescriptionIsBlank() {
        var command = new UpdateTodoCommand(UUID.randomUUID(), "");

        Set<ConstraintViolation<UpdateTodoCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description"));
    }

    @Test
    void updateTodoCommand_shouldHaveViolation_whenDescriptionIsTooLong() {
        var command = new UpdateTodoCommand(UUID.randomUUID(), "x".repeat(501));

        Set<ConstraintViolation<UpdateTodoCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("description"));
    }

    @Test
    void updateTodoCommand_shouldHaveNoViolations_whenCommandIsValid() {
        var command = new UpdateTodoCommand(UUID.randomUUID(), "Updated description");

        Set<ConstraintViolation<UpdateTodoCommand>> violations = validator.validate(command);

        assertThat(violations).isEmpty();
    }

    @Test
    void completeTodoCommand_shouldHaveViolation_whenTodoItemIdIsNull() {
        var command = new CompleteTodoCommand(null);

        Set<ConstraintViolation<CompleteTodoCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("todoItemId"));
    }

    @Test
    void copyTodoCommand_shouldHaveViolations_whenIdsAreEmpty() {
        var command = new CopyTodoCommand(new UUID(0, 0), new UUID(0, 0));

        Set<ConstraintViolation<CopyTodoCommand>> violations = validator.validate(command);

        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
            .containsExactlyInAnyOrder("userId", "todoId");
    }

    @Test
    void deleteTodoCommand_shouldHaveViolation_whenTodoItemIdIsEmpty() {
        var command = new DeleteTodoCommand(new UUID(0, 0));

        Set<ConstraintViolation<DeleteTodoCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("todoItemId"));
    }
}
