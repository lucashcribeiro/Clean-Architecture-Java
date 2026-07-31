package com.cleanarchitecture.webapi.endpoints.users;

import com.cleanarchitecture.application.abstractions.messaging.CommandHandler;
import com.cleanarchitecture.application.users.AccessTokensResponse;
import com.cleanarchitecture.application.users.login.LoginUserCommand;
import com.cleanarchitecture.sharedkernel.Result;
import com.cleanarchitecture.webapi.endpoints.Tags;
import com.cleanarchitecture.webapi.infrastructure.ApiResults;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = Tags.USERS)
class LoginUserEndpoint {

    record Request(String email, String password) {
    }

    private final CommandHandler<LoginUserCommand, AccessTokensResponse> handler;

    LoginUserEndpoint(CommandHandler<LoginUserCommand, AccessTokensResponse> handler) {
        this.handler = handler;
    }

    @PostMapping("/users/login")
    ResponseEntity<?> handle(@RequestBody Request request) {
        var command = new LoginUserCommand(request.email(), request.password());

        Result<AccessTokensResponse> result = handler.handle(command);

        return result.match(ResponseEntity::ok, ApiResults::problem);
    }
}
