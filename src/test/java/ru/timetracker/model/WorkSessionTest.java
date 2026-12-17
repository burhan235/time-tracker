package ru.timetracker.model;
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

class WorkSessionTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    WorkSession active = new WorkSession(A,B,T,null);

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"active", "equal", "later", "earlier", "nullId", "nullTask", "nullStart"})
    void constructorValidation(String scenario) throws Exception {
        switch (scenario) {
            case "active" -> { assertNull(active.end()); }
            case "equal" -> { assertEquals(T,new WorkSession(A,B,T,T).end()); }
            case "later" -> { assertEquals(T.plusSeconds(5),new WorkSession(A,B,T,T.plusSeconds(5)).end()); }
            case "earlier" -> { assertThrows(IllegalArgumentException.class,()->new WorkSession(A,B,T,T.minusSeconds(1))); }
            case "nullId" -> { assertThrows(NullPointerException.class,()->new WorkSession(null,B,T,null)); }
            case "nullTask" -> { assertThrows(NullPointerException.class,()->new WorkSession(A,null,T,null)); }
            case "nullStart" -> { assertThrows(NullPointerException.class,()->new WorkSession(A,B,null,null)); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"zero", "one", "identity", "immutable", "negative", "nullEnd"})
    void finish(String scenario) throws Exception {
        switch (scenario) {
            case "zero" -> { assertEquals(T,active.finish(T).end()); }
            case "one" -> { assertEquals(T.plusSeconds(1),active.finish(T.plusSeconds(1)).end()); }
            case "identity" -> { WorkSession w=active.finish(T.plusSeconds(9)); assertEquals(A,w.id()); assertEquals(B,w.taskId()); assertEquals(T,w.start()); }
            case "immutable" -> { active.finish(T.plusSeconds(3)); assertNull(active.end()); }
            case "negative" -> { assertThrows(IllegalArgumentException.class,()->active.finish(T.minusSeconds(1))); }
            case "nullEnd" -> { assertThrows(NullPointerException.class,()->active.finish(null)); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"zero", "one", "minute", "fraction", "day", "unfinished"})
    void duration(String scenario) throws Exception {
        switch (scenario) {
            case "zero" -> { assertEquals(Duration.ZERO,active.finish(T).duration()); }
            case "one" -> { assertEquals(Duration.ofSeconds(1),active.finish(T.plusSeconds(1)).duration()); }
            case "minute" -> { assertEquals(Duration.ofMinutes(1),active.finish(T.plusSeconds(60)).duration()); }
            case "fraction" -> { assertEquals(Duration.ofMillis(500),active.finish(T.plusMillis(500)).duration()); }
            case "day" -> { assertEquals(Duration.ofDays(1),active.finish(T.plusSeconds(86400)).duration()); }
            case "unfinished" -> { assertThrows(NullPointerException.class,active::duration); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
