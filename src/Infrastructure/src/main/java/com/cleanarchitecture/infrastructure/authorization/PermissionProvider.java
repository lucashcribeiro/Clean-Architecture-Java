package com.cleanarchitecture.infrastructure.authorization;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

/**
 * Resolves the permissions of a user. The template grants a static set;
 * replace with a database or claims-based lookup as your model grows.
 */
@Component
public class PermissionProvider {

    public Set<String> getForUserId(UUID userId) {
        return Set.of("users:access");
    }
}
