package br.ufla.taskservice.model;

import java.time.Instant;

public record Task(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Instant createdAt
) {
    public Task withStatus(TaskStatus newStatus) {
        return new Task(id, title, description, newStatus, createdAt);
    }

    public Task withContent(String newTitle, String newDescription) {
        return new Task(id, newTitle, newDescription, status, createdAt);
    }
}
