package com.cleanarchitecture.infrastructure.authentication;

import com.cleanarchitecture.application.abstractions.authentication.PasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class BCryptPasswordHasher implements PasswordHasher {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(String password) {
        return encoder.encode(password);
    }

    @Override
    public boolean verify(String password, String passwordHash) {
        return encoder.matches(password, passwordHash);
    }
}
