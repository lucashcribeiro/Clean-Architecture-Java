package com.cleanarchitecture.infrastructure.authentication;

public final class UserContextUnavailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public UserContextUnavailableException() {
        super("User context is unavailable");
    }
}
