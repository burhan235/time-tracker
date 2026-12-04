package ru.timetracker.model;
import java.util.UUID;
public record Task(UUID id, String name) {
    public Task { if (id == null || name == null || name.isBlank() || name.length() > 100) throw new IllegalArgumentException("Название: от 1 до 100 символов"); }
    public UUID getId() { return id; }
    public String getName() { return name; }
}
