package com.cleanarchitecture.webapi.endpoints.users;

import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.users.register.RegisterUserCommand;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.webapi.endpoints.Tags;
import com.cleanarchitecture.webapi.infrastructure.ApiResults;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@Tag(name = Tags.USERS)
class RegisterUserEndpoint {

    record Request(String email, String firstName, String lastName, String password) {
    }

    private final CommandHandler<RegisterUserCommand, UUID> handler;

    RegisterUserEndpoint(CommandHandler<RegisterUserCommand, UUID> handler) {
        this.handler = handler;
    }

    @PostMapping("/users/register")
    ResponseEntity<?> handle(@RequestBody Request request) {
        var command = new RegisterUserCommand(
            request.email(),
            request.firstName(),
            request.lastName(),
            request.password());

        Result<UUID> result = handler.handle(command);

        return result.match(ResponseEntity::ok, ApiResults::problem);
    }
}
