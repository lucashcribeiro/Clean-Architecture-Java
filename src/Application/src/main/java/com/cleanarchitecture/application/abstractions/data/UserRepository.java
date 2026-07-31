package com.cleanarchitecture.application.abstractions.data;

import com.cleanarchitecture.domain.users.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    Optional<User> findById(UUID userId);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    void save(User user);
}
