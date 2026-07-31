package com.cleanarchitecture.application.users.refresh;

import com.cleanarchitecture.application.abstractions.messaging.Command;
import com.cleanarchitecture.application.users.AccessTokensResponse;
import jakarta.validation.constraints.NotBlank;

public record RefreshTokenCommand(@NotBlank String refreshToken)
    implements Command<AccessTokensResponse> {
}
