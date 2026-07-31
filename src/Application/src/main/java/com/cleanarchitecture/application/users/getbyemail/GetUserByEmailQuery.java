package com.cleanarchitecture.application.users.getbyemail;

import com.cleanarchitecture.application.abstractions.messaging.Query;

public record GetUserByEmailQuery(String email)
    implements Query<UserResponse> {
}
