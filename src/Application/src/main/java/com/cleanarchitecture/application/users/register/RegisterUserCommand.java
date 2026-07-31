package com.cleanarchitecture.application.users.register;

import com.cleanarchitecture.application.abstractions.messaging.Command;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RegisterUserCommand(
    @NotBlank @Email String email,
    @NotBlank String firstName,
    @NotBlank String lastName,
    @NotBlank @Size(min = 8) String password)
    implements Command<UUID> {
}
