package ru.timetracker.model;
import java.util.*;
import java.time.*;
public record Report(Map<UUID,Duration> totals, Duration total) {
    public Report { totals = Collections.unmodifiableMap(new LinkedHashMap<>(totals)); }
}
