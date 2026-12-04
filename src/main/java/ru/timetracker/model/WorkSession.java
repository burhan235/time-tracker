package ru.timetracker.model;
import java.time.*;
import java.util.*;
public record WorkSession(UUID id, UUID taskId, Instant start, Instant end) {
    public WorkSession { Objects.requireNonNull(id); Objects.requireNonNull(taskId); Objects.requireNonNull(start); if(end != null && end.isBefore(start)) throw new IllegalArgumentException("Конец раньше начала"); }
    public WorkSession finish(Instant end) { return new WorkSession(id, taskId, start, Objects.requireNonNull(end)); }
    public Duration duration() { return Duration.between(start, Objects.requireNonNull(end)); }
}
