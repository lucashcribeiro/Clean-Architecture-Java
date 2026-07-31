package com.cleanarchitecture.application.users;

import com.cleanarchitecture.application.users.register.RegisterUserCommand;
import com.cleanarchitecture.application.users.refresh.RefreshTokenCommand;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UserValidatorsTests {

    private static final Validator validator =
        Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void registerUserCommand_shouldHaveViolation_whenEmailIsInvalid() {
        var command = new RegisterUserCommand("not-an-email", "Ana", "Silva", "password123");

        Set<ConstraintViolation<RegisterUserCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("email"));
    }

    @Test
    void registerUserCommand_shouldHaveViolation_whenPasswordIsTooShort() {
        var command = new RegisterUserCommand("ana@test.com", "Ana", "Silva", "short");

        Set<ConstraintViolation<RegisterUserCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("password"));
    }

    @Test
    void registerUserCommand_shouldHaveNoViolations_whenCommandIsValid() {
        var command = new RegisterUserCommand("ana@test.com", "Ana", "Silva", "password123");

        Set<ConstraintViolation<RegisterUserCommand>> violations = validator.validate(command);

        assertThat(violations).isEmpty();
    }

    @Test
    void refreshTokenCommand_shouldHaveViolation_whenTokenIsBlank() {
        var command = new RefreshTokenCommand(" ");

        Set<ConstraintViolation<RefreshTokenCommand>> violations = validator.validate(command);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("refreshToken"));
    }

}
