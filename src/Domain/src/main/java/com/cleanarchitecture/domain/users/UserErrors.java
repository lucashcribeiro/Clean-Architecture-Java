package com.cleanarchitecture.domain.users;

import com.cleanarchitecture.sharedkernel.Error;

import java.util.UUID;

public final class UserErrors {

    public static final Error NOT_FOUND_BY_EMAIL = Error.notFound(
        "Users.NotFoundByEmail",
        "The user with the specified email was not found");

    public static final Error EMAIL_NOT_UNIQUE = Error.conflict(
        "Users.EmailNotUnique",
        "The provided email is not unique");

    public static final Error INVALID_REFRESH_TOKEN = Error.problem(
        "Users.InvalidRefreshToken",
        "The provided refresh token is invalid or has expired");

    private UserErrors() {
    }

    public static Error notFound(UUID userId) {
        return Error.notFound(
            "Users.NotFound",
            "The user with the Id = '%s' was not found".formatted(userId));
    }

    public static Error unauthorized() {
        return Error.failure(
            "Users.Unauthorized",
            "You are not authorized to perform this action.");
    }
}
