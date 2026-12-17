package ru.timetracker.support;
import ru.timetracker.model.*;
import ru.timetracker.repository.*;
import java.io.IOException;
import java.time.*;
import java.util.*;
public final class Fixtures {
    private Fixtures() {}
    public static final Instant T = Instant.parse("2026-12-04T10:00:00Z");
    public static final UUID A = UUID.fromString("00000000-0000-0000-0000-000000000001");
    public static final UUID B = UUID.fromString("00000000-0000-0000-0000-000000000002");
    public static Task task(UUID id, String name) { return new Task(id, name); }
    public static WorkSession session(UUID task, long start, long end) {
        return new WorkSession(UUID.randomUUID(), task, T.plusSeconds(start), T.plusSeconds(end));
    }
    public static class MemoryRepository implements Repository {
        public final List<Task> tasks = new ArrayList<>();
        public final List<WorkSession> sessions = new ArrayList<>();
        public boolean failRead, failWrite;
        public List<Task> loadTasks() throws IOException { if (failRead) throw new IOException("read"); return new ArrayList<>(tasks); }
        public List<WorkSession> loadSessions() throws IOException { if (failRead) throw new IOException("read"); return new ArrayList<>(sessions); }
        public void saveTask(Task t) throws IOException { if (failWrite) throw new IOException("write"); tasks.add(t); }
        public void saveSession(WorkSession w) throws IOException { if (failWrite) throw new IOException("write"); sessions.add(w); }
    }
    public static class MutableClock extends Clock {
        private Instant now = T;
        public void advance(long seconds) { now = now.plusSeconds(seconds); }
        public ZoneId getZone(){ return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone){ return Clock.fixed(now,zone); }
        public Instant instant(){ return now; }
    }
}

