package com.cleanarchitecture.application.abstractions.data;

import com.cleanarchitecture.domain.todos.TodoItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TodoItemRepository {

    Optional<TodoItem> findByIdAndUserId(UUID todoItemId, UUID userId);

    List<TodoItem> findAllByUserId(UUID userId);

    void save(TodoItem todoItem);

    void delete(TodoItem todoItem);
}
