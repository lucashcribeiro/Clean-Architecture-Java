package com.cleanarchitecture.application.todos;

import java.util.UUID;

public final class TodoCacheKeys {

    private TodoCacheKeys() {
    }

    public static String byId(UUID userId, UUID todoItemId) {
        return "todos-%s-%s".formatted(userId, todoItemId);
    }
}
