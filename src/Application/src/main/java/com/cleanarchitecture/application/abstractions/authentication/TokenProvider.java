package com.cleanarchitecture.application.abstractions.authentication;

import com.cleanarchitecture.domain.users.User;

public interface TokenProvider {

    String create(User user);

    String generateRefreshToken();
}
