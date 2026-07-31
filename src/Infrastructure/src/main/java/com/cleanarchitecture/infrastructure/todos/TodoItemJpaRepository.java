package com.cleanarchitecture.infrastructure.todos;

import com.cleanarchitecture.domain.todos.TodoItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface TodoItemJpaRepository extends JpaRepository<TodoItem, UUID> {

    Optional<TodoItem> findByIdAndUserId(UUID id, UUID userId);

    List<TodoItem> findAllByUserId(UUID userId);
}
