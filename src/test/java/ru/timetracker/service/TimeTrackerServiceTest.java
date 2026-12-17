package ru.timetracker.service;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import ru.timetracker.model.*;
import ru.timetracker.repository.*;
import ru.timetracker.service.*;
import ru.timetracker.ui.*;
import ru.timetracker.support.*;
import java.util.*;
import java.time.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

class TimeTrackerServiceTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    Fixtures.MemoryRepository r = new Fixtures.MemoryRepository();
    Fixtures.MutableClock clock=new Fixtures.MutableClock();
    TimeTrackerService s=new TimeTrackerService(r,clock);
    Task a=new Task(A,"Учёба"), b=new Task(B,"Работа");
    void seed(){r.tasks.add(a);r.tasks.add(b);}
    void active() throws IOException {seed();s.start(A);}

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"normal", "trim", "unique", "blank", "tooLong", "writeFailure"})
    void createTask(String scenario) throws Exception {
        switch (scenario) {
            case "normal" -> { Task t=s.createTask("Учёба"); assertEquals(t,r.tasks.get(0)); }
            case "trim" -> { assertEquals("A",s.createTask("  A  ").name()); }
            case "unique" -> { assertNotEquals(s.createTask("A").id(),s.createTask("A").id()); }
            case "blank" -> { assertThrows(IllegalArgumentException.class,()->s.createTask(" ")); assertTrue(r.tasks.isEmpty()); }
            case "tooLong" -> { assertThrows(IllegalArgumentException.class,()->s.createTask("x".repeat(101))); }
            case "writeFailure" -> { r.failWrite=true; assertThrows(IOException.class,()->s.createTask("A")); assertTrue(r.tasks.isEmpty()); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "one", "multiple", "created", "copy", "readFailure"})
    void listTasks(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { assertTrue(s.listTasks().isEmpty()); }
            case "one" -> { r.tasks.add(a); assertEquals(List.of(a),s.listTasks()); }
            case "multiple" -> { seed(); assertEquals(List.of(a,b),s.listTasks()); }
            case "created" -> { Task t=s.createTask("A"); assertEquals(List.of(t),s.listTasks()); }
            case "copy" -> { seed(); s.listTasks().clear(); assertEquals(2,s.listTasks().size()); }
            case "readFailure" -> { r.failRead=true; assertThrows(IOException.class,s::listTasks); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"initial", "started", "stopped", "invalidStart", "failedStop", "restart"})
    void isActive(String scenario) throws Exception {
        switch (scenario) {
            case "initial" -> { assertFalse(s.isActive()); }
            case "started" -> { active(); assertTrue(s.isActive()); }
            case "stopped" -> { active(); s.stop(); assertFalse(s.isActive()); }
            case "invalidStart" -> { assertThrows(IllegalArgumentException.class,()->s.start(A)); assertFalse(s.isActive()); }
            case "failedStop" -> { active(); r.failWrite=true; assertThrows(IOException.class,s::stop); assertTrue(s.isActive()); }
            case "restart" -> { active(); s.stop(); s.start(B); assertTrue(s.isActive()); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"valid", "unknown", "empty", "second", "readFailure", "afterStop"})
    void start(String scenario) throws Exception {
        switch (scenario) {
            case "valid" -> { active(); assertTrue(s.isActive()); }
            case "unknown" -> { seed(); assertThrows(IllegalArgumentException.class,()->s.start(UUID.randomUUID())); }
            case "empty" -> { assertThrows(IllegalArgumentException.class,()->s.start(A)); }
            case "second" -> { active(); assertThrows(IllegalStateException.class,()->s.start(B)); }
            case "readFailure" -> { r.failRead=true; assertThrows(IOException.class,()->s.start(A)); assertFalse(s.isActive()); }
            case "afterStop" -> { active(); s.stop(); s.start(B); assertEquals(B,s.stop().taskId()); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"zero", "seconds", "minute", "negative", "inactive", "afterStop"})
    void elapsed(String scenario) throws Exception {
        switch (scenario) {
            case "zero" -> { active(); assertEquals(Duration.ZERO,s.elapsed()); }
            case "seconds" -> { active(); clock.advance(7); assertEquals(Duration.ofSeconds(7),s.elapsed()); }
            case "minute" -> { active(); clock.advance(60); assertEquals(Duration.ofMinutes(1),s.elapsed()); }
            case "negative" -> { active(); clock.advance(-5); assertEquals(Duration.ZERO,s.elapsed()); }
            case "inactive" -> { assertThrows(IllegalStateException.class,s::elapsed); }
            case "afterStop" -> { active(); s.stop(); assertThrows(IllegalStateException.class,s::elapsed); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"duration", "zero", "persist", "noActive", "failureRetry", "twice"})
    void stop(String scenario) throws Exception {
        switch (scenario) {
            case "duration" -> { active(); clock.advance(11); assertEquals(Duration.ofSeconds(11),s.stop().duration()); }
            case "zero" -> { active(); assertEquals(Duration.ZERO,s.stop().duration()); }
            case "persist" -> { active(); WorkSession w=s.stop(); assertEquals(List.of(w),r.sessions); assertEquals(A,w.taskId()); }
            case "noActive" -> { assertThrows(IllegalStateException.class,s::stop); }
            case "failureRetry" -> { active(); r.failWrite=true; assertThrows(IOException.class,s::stop); assertTrue(s.isActive()); r.failWrite=false; clock.advance(3); assertEquals(Duration.ofSeconds(3),s.stop().duration()); }
            case "twice" -> { active(); s.stop(); assertThrows(IllegalStateException.class,s::stop); assertEquals(1,r.sessions.size()); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
