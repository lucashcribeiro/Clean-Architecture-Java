package com.cleanarchitecture.application.users.login;

import com.cleanarchitecture.application.abstractions.messaging.Command;
import com.cleanarchitecture.application.users.AccessTokensResponse;

public record LoginUserCommand(
    String email,
    String password)
    implements Command<AccessTokensResponse> {
}
