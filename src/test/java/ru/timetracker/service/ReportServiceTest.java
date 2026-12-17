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

class ReportServiceTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    Fixtures.MemoryRepository r=new Fixtures.MemoryRepository();
    ReportService s=new ReportService(r);
    void add(UUID id,long a,long b){r.sessions.add(Fixtures.session(id,a,b));}
    Report report(long a,long b) throws IOException{return s.generate(T.plusSeconds(a),T.plusSeconds(b));}

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "one", "two", "order", "copy", "failure"})
    void history(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { assertTrue(s.history().isEmpty()); }
            case "one" -> { add(A,0,4); assertEquals(r.sessions,s.history()); }
            case "two" -> { add(A,0,4); add(B,4,9); assertEquals(2,s.history().size()); }
            case "order" -> { add(B,4,9); add(A,0,4); assertEquals(r.sessions,s.history()); }
            case "copy" -> { add(A,0,4); s.history().clear(); assertEquals(1,r.sessions.size()); }
            case "failure" -> { r.failRead=true; assertThrows(IOException.class,s::history); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "aggregate", "clipBoth", "touchBoundary", "equal", "reversed", "readFailure"})
    void generate(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { assertEquals(Duration.ZERO,report(0,10).total()); }
            case "aggregate" -> { add(A,0,4); add(A,4,9); add(B,0,3); Report q=report(0,10); assertEquals(Duration.ofSeconds(9),q.totals().get(A)); assertEquals(Duration.ofSeconds(12),q.total()); }
            case "clipBoth" -> { add(A,0,10); assertEquals(Duration.ofSeconds(4),report(3,7).total()); }
            case "touchBoundary" -> { add(A,0,4); add(B,8,12); assertEquals(Duration.ZERO,report(4,8).total()); }
            case "equal" -> { assertThrows(IllegalArgumentException.class,()->report(4,4)); }
            case "reversed" -> { assertThrows(IllegalArgumentException.class,()->report(8,4)); }
            case "readFailure" -> { r.failRead=true; assertThrows(IOException.class,()->report(0,10)); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
