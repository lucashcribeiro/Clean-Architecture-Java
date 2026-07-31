package com.cleanarchitecture.domain.todos;

import com.cleanarchitecture.sharedkernel.Entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TodoItem extends Entity {

    private UUID id;
    private UUID userId;
    private String description;
    private Instant dueDate;
    private List<String> labels = new ArrayList<>();
    private Priority priority;
    private boolean completed;
    private Instant completedAt;
    private Instant createdAt;

    protected TodoItem() {
        // Persistence-only constructor (mapped externally in infrastructure/orm.xml).
    }

    public TodoItem(
            UUID userId,
            String description,
            Instant dueDate,
            List<String> labels,
            Priority priority,
            Instant createdAt) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.description = description;
        this.dueDate = dueDate;
        this.labels = new ArrayList<>(labels);
        this.priority = priority;
        this.completed = false;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getDueDate() {
        return dueDate;
    }

    public void setDueDate(Instant dueDate) {
        this.dueDate = dueDate;
    }

    public List<String> getLabels() {
        return List.copyOf(labels);
    }

    public void setLabels(List<String> labels) {
        this.labels = new ArrayList<>(labels);
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
