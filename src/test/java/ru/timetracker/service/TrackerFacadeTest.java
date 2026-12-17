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

class TrackerFacadeTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    Fixtures.MemoryRepository r=new Fixtures.MemoryRepository();
    Fixtures.MutableClock clock=new Fixtures.MutableClock();
    TrackerFacade f=new TrackerFacade(r,clock);
    Task a=new Task(A,"A"), b=new Task(B,"B");
    void seed(){r.tasks.add(a);r.tasks.add(b);}
    void active() throws IOException{seed();f.start(A);}
    void add(UUID id,long start,long end){r.sessions.add(Fixtures.session(id,start,end));}

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"normal", "trim", "persist", "unique", "blank", "failure"})
    void createTask(String scenario) throws Exception {
        switch (scenario) {
            case "normal" -> { assertEquals("A",f.createTask("A").name()); }
            case "trim" -> { assertEquals("A",f.createTask(" A ").name()); }
            case "persist" -> { assertEquals(f.createTask("A"),r.tasks.get(0)); }
            case "unique" -> { assertNotEquals(f.createTask("A").id(),f.createTask("A").id()); }
            case "blank" -> { assertThrows(IllegalArgumentException.class,()->f.createTask(" ")); }
            case "failure" -> { r.failWrite=true; assertThrows(IOException.class,()->f.createTask("A")); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "one", "two", "created", "copy", "failure"})
    void listTasks(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { assertTrue(f.listTasks().isEmpty()); }
            case "one" -> { r.tasks.add(a); assertEquals(List.of(a),f.listTasks()); }
            case "two" -> { seed(); assertEquals(List.of(a,b),f.listTasks()); }
            case "created" -> { Task t=f.createTask("C"); assertEquals(List.of(t),f.listTasks()); }
            case "copy" -> { seed(); f.listTasks().clear(); assertEquals(2,f.listTasks().size()); }
            case "failure" -> { r.failRead=true; assertThrows(IOException.class,f::listTasks); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"valid", "unknown", "empty", "repeat", "afterStop", "failure"})
    void start(String scenario) throws Exception {
        switch (scenario) {
            case "valid" -> { active(); assertTrue(f.isActive()); }
            case "unknown" -> { seed(); assertThrows(IllegalArgumentException.class,()->f.start(UUID.randomUUID())); }
            case "empty" -> { assertThrows(IllegalArgumentException.class,()->f.start(A)); }
            case "repeat" -> { active(); assertThrows(IllegalStateException.class,()->f.start(B)); }
            case "afterStop" -> { active(); f.stop(); f.start(B); assertTrue(f.isActive()); }
            case "failure" -> { r.failRead=true; assertThrows(IOException.class,()->f.start(A)); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"zero", "seven", "minute", "backwards", "inactive", "afterStop"})
    void elapsed(String scenario) throws Exception {
        switch (scenario) {
            case "zero" -> { active(); assertEquals(Duration.ZERO,f.elapsed()); }
            case "seven" -> { active(); clock.advance(7); assertEquals(Duration.ofSeconds(7),f.elapsed()); }
            case "minute" -> { active(); clock.advance(60); assertEquals(Duration.ofMinutes(1),f.elapsed()); }
            case "backwards" -> { active(); clock.advance(-1); assertEquals(Duration.ZERO,f.elapsed()); }
            case "inactive" -> { assertThrows(IllegalStateException.class,f::elapsed); }
            case "afterStop" -> { active(); f.stop(); assertThrows(IllegalStateException.class,f::elapsed); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"zero", "time", "persist", "inactive", "failure", "retry"})
    void stop(String scenario) throws Exception {
        switch (scenario) {
            case "zero" -> { active(); assertEquals(Duration.ZERO,f.stop().duration()); }
            case "time" -> { active(); clock.advance(11); assertEquals(Duration.ofSeconds(11),f.stop().duration()); }
            case "persist" -> { active(); WorkSession w=f.stop(); assertEquals(List.of(w),r.sessions); }
            case "inactive" -> { assertThrows(IllegalStateException.class,f::stop); }
            case "failure" -> { active(); r.failWrite=true; assertThrows(IOException.class,f::stop); assertTrue(f.isActive()); }
            case "retry" -> { active(); r.failWrite=true; assertThrows(IOException.class,f::stop); r.failWrite=false; f.stop(); assertFalse(f.isActive()); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"initial", "start", "stop", "invalid", "failSave", "next"})
    void isActive(String scenario) throws Exception {
        switch (scenario) {
            case "initial" -> { assertFalse(f.isActive()); }
            case "start" -> { active(); assertTrue(f.isActive()); }
            case "stop" -> { active(); f.stop(); assertFalse(f.isActive()); }
            case "invalid" -> { assertThrows(IllegalArgumentException.class,()->f.start(A)); assertFalse(f.isActive()); }
            case "failSave" -> { active(); r.failWrite=true; assertThrows(IOException.class,f::stop); assertTrue(f.isActive()); }
            case "next" -> { active(); f.stop(); f.start(B); assertTrue(f.isActive()); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "one", "multiple", "activeNotSaved", "completed", "failure"})
    void history(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { assertTrue(f.history().isEmpty()); }
            case "one" -> { add(A,0,1); assertEquals(1,f.history().size()); }
            case "multiple" -> { add(A,0,1); add(B,1,3); assertEquals(r.sessions,f.history()); }
            case "activeNotSaved" -> { active(); assertTrue(f.history().isEmpty()); }
            case "completed" -> { active(); WorkSession w=f.stop(); assertEquals(List.of(w),f.history()); }
            case "failure" -> { r.failRead=true; assertThrows(IOException.class,f::history); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "one", "two", "order", "created", "failure"})
    void names(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { assertTrue(f.names().isEmpty()); }
            case "one" -> { r.tasks.add(a); assertEquals(Map.of(A,"A"),f.names()); }
            case "two" -> { seed(); assertEquals(Map.of(A,"A",B,"B"),f.names()); }
            case "order" -> { seed(); assertEquals(List.of(A,B),new ArrayList<>(f.names().keySet())); }
            case "created" -> { Task t=f.createTask("Учёба"); assertEquals("Учёба",f.names().get(t.id())); }
            case "failure" -> { r.failRead=true; assertThrows(IOException.class,f::names); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "text", "csv", "clip", "invalid", "customStrategy"})
    void report(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { assertEquals("Итого: 0 с",f.report(T,T.plusSeconds(10),new TextReportFormatter())); }
            case "text" -> { seed(); add(A,0,11); assertEquals("A: 11 с\nИтого: 11 с",f.report(T,T.plusSeconds(12),new TextReportFormatter())); }
            case "csv" -> { seed(); add(A,0,11); assertTrue(f.report(T,T.plusSeconds(12),new CsvReportFormatter()).endsWith("Итого;11")); }
            case "clip" -> { seed(); add(A,0,10); assertTrue(f.report(T.plusSeconds(2),T.plusSeconds(6),new TextReportFormatter()).endsWith("4 с")); }
            case "invalid" -> { assertThrows(IllegalArgumentException.class,()->f.report(T,T,new TextReportFormatter())); }
            case "customStrategy" -> { assertEquals("custom",f.report(T,T.plusSeconds(1),(report,names)->"custom")); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
