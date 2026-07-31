package com.cleanarchitecture.application.abstractions.authentication;

public interface PasswordHasher {

    String hash(String password);

    boolean verify(String password, String passwordHash);
}
