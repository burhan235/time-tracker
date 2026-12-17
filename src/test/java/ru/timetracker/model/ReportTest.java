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

class ReportTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "single", "copy", "readonly", "order", "total"})
    void constructorAndAccessors(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { Report r=new Report(Map.of(),Duration.ZERO); assertTrue(r.totals().isEmpty()); assertEquals(Duration.ZERO,r.total()); }
            case "single" -> { Report r=new Report(Map.of(A,Duration.ofSeconds(2)),Duration.ofSeconds(2)); assertEquals(Duration.ofSeconds(2),r.totals().get(A)); }
            case "copy" -> { Map<UUID,Duration> m=new LinkedHashMap<>(); m.put(A,Duration.ZERO); Report r=new Report(m,Duration.ZERO); m.clear(); assertTrue(r.totals().containsKey(A)); }
            case "readonly" -> { Report r=new Report(Map.of(),Duration.ZERO); assertThrows(UnsupportedOperationException.class,()->r.totals().put(A,Duration.ZERO)); }
            case "order" -> { Map<UUID,Duration> m=new LinkedHashMap<>(); m.put(B,Duration.ZERO); m.put(A,Duration.ZERO); assertEquals(List.of(B,A),new ArrayList<>(new Report(m,Duration.ZERO).totals().keySet())); }
            case "total" -> { Report r=new Report(Map.of(A,Duration.ofSeconds(4),B,Duration.ofSeconds(2)),Duration.ofSeconds(6)); assertEquals(Duration.ofSeconds(6),r.total()); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
