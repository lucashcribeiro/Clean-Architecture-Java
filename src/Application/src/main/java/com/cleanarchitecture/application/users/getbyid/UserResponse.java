package com.cleanarchitecture.application.users.getbyid;

import java.util.UUID;

public record UserResponse(
    UUID id,
    String email,
    String firstName,
    String lastName) {
}
