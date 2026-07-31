package com.cleanarchitecture.application.users.getbyid;

import com.cleanarchitecture.application.abstractions.messaging.Query;

import java.util.UUID;

public record GetUserByIdQuery(UUID userId) implements Query<UserResponse> {
}
