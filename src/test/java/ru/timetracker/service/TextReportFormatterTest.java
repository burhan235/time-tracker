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

class TextReportFormatterTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    Report one(){return new Report(Map.of(A,Duration.ofSeconds(11)),Duration.ofSeconds(11));}
    Report two(){Map<UUID,Duration> m=new LinkedHashMap<>();m.put(A,Duration.ofSeconds(4));m.put(B,Duration.ofSeconds(2));return new Report(m,Duration.ofSeconds(6));}
    ReportFormatter f=new TextReportFormatter();

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "one", "fallback", "two", "unicode", "fraction"})
    void format(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { assertEquals("Итого: 0 с",f.format(new Report(Map.of(),Duration.ZERO),Map.of())); }
            case "one" -> { assertEquals("Учёба: 11 с\nИтого: 11 с",f.format(one(),Map.of(A,"Учёба"))); }
            case "fallback" -> { assertTrue(f.format(one(),Map.of()).startsWith(A+": 11 с")); }
            case "two" -> { assertEquals("A: 4 с\nB: 2 с\nИтого: 6 с",f.format(two(),Map.of(A,"A",B,"B"))); }
            case "unicode" -> { assertTrue(f.format(one(),Map.of(A,"Работа ☃")).contains("Работа ☃")); }
            case "fraction" -> { assertTrue(f.format(new Report(Map.of(A,Duration.ofMillis(1999)),Duration.ofMillis(1999)),Map.of(A,"A")).contains("Итого: 1 с")); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
